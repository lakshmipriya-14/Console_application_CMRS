import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

// ================================================================
// RentalService - all business rules
//
// RULES IN THIS VERSION:
// 1. End date must be strictly AFTER start date
// 2. No cash — only GCASH or BANK_TRANSFER
// 3. Payment must happen BEFORE rental is approved
//    (PENDING -> pay -> AWAITING_APPROVAL -> manager approves -> APPROVED)
// 4. Customer cancel only allowed if >= 2 days before start date
// 5. Extension needs manager/owner approval
//    (customer requests -> PENDING extension -> manager approves/rejects)
// 6. Job completion 3 steps:
//    Step 1 - Operator/Driver marks done (their menu)
//    Step 2 - Customer confirms done (customer menu)
//    Step 3 - Manager finalises return (manager menu)
// ================================================================
public class RentalService {
    private DataStore store;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RentalService(DataStore store) {
        this.store = store;
    }

    private LocalDate parseDate(String s) throws Exception {
        try {
            return LocalDate.parse(s, DATE_FMT);
        } catch (Exception e) {
            throw new Exception("Invalid date: " + s + ". Use DD/MM/YYYY.");
        }
    }

    private int daysBetween(String start, String end) throws Exception {
        return (int) ChronoUnit.DAYS.between(parseDate(start), parseDate(end));
    }

    // Cost breakdown: [0]=base [1]=opFee [2]=delFee [3]=total
    public double[] calculateCost(EquipmentItem item, int qty, int days,
            boolean needsOp, boolean needsDel) {
        double base = item.getDailyRate() * qty * days;
        double opFee = 0.0, delFee = 0.0;
        if (needsOp) {
            Operator op = store.findAvailableOperator(item.getType());
            if (op != null)
                opFee = op.getDailyRate() * days;
        }
        if (needsDel)
            delFee = item.getDeliveryFee();
        return new double[] { base, opFee, delFee, base + opFee + delFee };
    }

    // ================================================================
    // RULE 1+3: CREATE RENTAL
    // End date > start date strictly
    // Start date not in past
    // Status = PENDING until payment done
    // Date conflict check: cannot book same item if dates overlap
    // with any existing AWAITING_APPROVAL/APPROVED/ACTIVE rental
    // ================================================================
    public Rental createRental(int custId, int itemId, int qty,
            String startDate, String endDate,
            boolean needsOp, boolean needsDel,
            String delAddr) throws Exception {
        EquipmentItem item = store.findItemById(itemId);
        if (item == null || !item.isActive())
            throw new Exception("Equipment not found.");
        if (!item.canRent(qty))
            throw new Exception("Only " + item.getAvailableQty() + " unit(s) available.");

        LocalDate start = parseDate(startDate);
        LocalDate end = parseDate(endDate);
        if (!end.isAfter(start))
            throw new Exception("End date must be after start date.");
        int days = daysBetween(startDate, endDate);
        if (days < 1)
            throw new Exception("Minimum 1 day rental.");
        if (start.isBefore(LocalDate.now()))
            throw new Exception("Start date cannot be in the past.");

        // Check for date conflicts with existing rentals for the same item
        checkDateConflict(itemId, startDate, endDate, qty, -1);

        Rental r = new Rental(custId, itemId, qty, startDate, endDate, days,
                needsOp, needsDel, delAddr);
        store.addRental(r);
        double[] c = calculateCost(item, qty, days, needsOp, needsDel);
        Payment p = new Payment(r.getRentalId(), c[0], c[1], c[2]);
        store.addPayment(p);
        r.setPaymentId(p.getPaymentId());
        store.saveAll();
        return r;
    }

    // ================================================================
    // DATE CONFLICT CHECK
    // Two rentals OVERLAP if: startA < endB AND endA > startB
    // Example:
    // Rental A: 23/03 to 25/03
    // Rental B: 13/03 to 14/03 → NO overlap → ALLOWED
    // Rental C: 24/03 to 26/03 → OVERLAPS A → BLOCKED
    // Rental D: 20/03 to 24/03 → OVERLAPS A → BLOCKED
    //
    // Uses availableQty to allow multiple units:
    // If item has 3 units and 2 are already booked for the dates,
    // 1 more can still be booked.
    //
    // excludeRentalId = -1 means no exclusion (new booking)
    // excludeRentalId = existing id means skip that rental (for extension check)
    // ================================================================
    private void checkDateConflict(int itemId, String startDate, String endDate,
            int requestedQty, int excludeRentalId) throws Exception {
        LocalDate newStart = parseDate(startDate);
        LocalDate newEnd = parseDate(endDate);
        EquipmentItem item = store.findItemById(itemId);
        if (item == null)
            return;

        int totalUnits = item.getTotalQty();
        int maxConflictingQty = 0; // max units already booked on any single day in the range

        for (Rental existing : store.getRentals()) {
            if (existing.getItemId() != itemId)
                continue;
            if (existing.getRentalId() == excludeRentalId)
                continue;
            // Only check rentals that are active/booked (not rejected/cancelled/returned)
            String s = existing.getStatus();
            if (s.equals("REJECTED") || s.equals("CANCELLED") || s.equals("RETURNED"))
                continue;

            LocalDate existStart = parseDate(existing.getStartDate());
            LocalDate existEnd = parseDate(existing.getEndDate());

            // Overlap condition: newStart < existEnd AND newEnd > existStart
            boolean overlaps = newStart.isBefore(existEnd) && newEnd.isAfter(existStart);
            if (overlaps) {
                maxConflictingQty += existing.getQuantity();
            }
        }

        int remainingUnits = totalUnits - maxConflictingQty;
        if (requestedQty > remainingUnits) {
            throw new Exception(
                    "Date conflict! Only " + remainingUnits + " unit(s) of " +
                            item.getName() + " are free for " + startDate + " to " + endDate +
                            ". Other rentals already cover those dates.");
        }
    }

    // ================================================================
    // RULE 2+3: PAYMENT
    // - No cash allowed
    // - Payment date must be BEFORE the rental start date
    // (you cannot pay after the rental has already started or ended)
    // - After payment, status becomes AWAITING_APPROVAL
    // ================================================================
    public void processPayment(int rentalId, String method,
            String ref, String paymentDateStr) throws Exception {
        if (method.equalsIgnoreCase("CASH"))
            throw new Exception("Cash is not accepted. Please use GCASH or BANK_TRANSFER.");

        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental RNT#" + rentalId + " not found.");
        if (!r.getStatus().equals("PENDING"))
            throw new Exception("Only PENDING rentals can be paid. Status: " + r.getStatus());

        // Validate payment date must be before rental start date
        LocalDate payDate = parseDate(paymentDateStr);
        LocalDate startDate = parseDate(r.getStartDate());
        if (!payDate.isBefore(startDate))
            throw new Exception(
                    "Payment date (" + paymentDateStr + ") must be BEFORE the rental start date (" +
                            r.getStartDate() + "). You cannot pay after the rental has already started.");

        Payment p = store.findPaymentByRentalId(rentalId);
        if (p == null)
            throw new Exception("No payment record found.");
        if (p.getStatus().equals("PAID"))
            throw new Exception("Already paid.");

        p.markPaid(method, ref, paymentDateStr);
        r.setStatus("AWAITING_APPROVAL");
        store.saveAll();
        System.out.println("  [OK] Payment received via " + method + ".");
        System.out.println("  [OK] RNT#" + rentalId +
                " is now AWAITING_APPROVAL. Manager will review and approve.");
        p.printReceipt();
    }

    // ================================================================
    // APPROVE — only AWAITING_APPROVAL (paid) rentals
    // ================================================================
    public void approveRental(int rentalId, String note) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("RNT#" + rentalId + " not found.");
        if (!r.getStatus().equals("AWAITING_APPROVAL"))
            throw new Exception("Only paid rentals (AWAITING_APPROVAL) can be approved. " +
                    "Status: " + r.getStatus() +
                    (r.getStatus().equals("PENDING") ? " — Customer must pay first." : ""));

        EquipmentItem item = store.findItemById(r.getItemId());
        if (item == null)
            throw new Exception("Equipment no longer exists.");
        if (!item.canRent(r.getQuantity()))
            throw new Exception("Stock reduced. Only " + item.getAvailableQty() + " left.");

        item.rentOut(r.getQuantity());
        r.setStatus("APPROVED");
        if (note != null && !note.isEmpty())
            r.setRemarks(note);

        if (r.isNeedsOperator()) {
            Operator op = store.findAvailableOperator(item.getType());
            if (op != null) {
                op.assignAsOperator(rentalId);
                r.setOperatorId(op.getOperatorId());
                System.out.println("  [AUTO] Operator assigned: " + op.getName());
            } else
                System.out.println("  [WARN] No operator available.");
        }
        if (r.isNeedsDelivery()) {
            DeliveryAgent ag = store.findAvailableAgent();
            if (ag != null) {
                ag.assignDelivery(rentalId);
                r.setAgentId(ag.getAgentId());
                System.out.println("  [AUTO] Delivery agent: " + ag.getName());
            } else {
                Operator op2 = store.findAvailableOperatorForDelivery();
                if (op2 != null) {
                    op2.assignAsDriver(rentalId);
                    r.setAgentId(-(op2.getOperatorId()));
                    System.out.println("  [AUTO] Operator as driver: " + op2.getName());
                } else
                    System.out.println("  [WARN] No delivery personnel available.");
            }
        }
        store.saveAll();
        System.out.println("  [OK] RNT#" + rentalId + " APPROVED.");
    }

    // ================================================================
    // REJECT — only AWAITING_APPROVAL; refunds payment
    // ================================================================
    public void rejectRental(int rentalId, String reason) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (!r.getStatus().equals("AWAITING_APPROVAL"))
            throw new Exception("Only AWAITING_APPROVAL rentals can be rejected.");
        r.setStatus("REJECTED");
        r.setRemarks(reason);
        Payment p = store.findPaymentByRentalId(rentalId);
        if (p != null)
            p.refund();
        store.saveAll();
        System.out.println("  [OK] RNT#" + rentalId + " REJECTED. Payment refunded.");
    }

    // ================================================================
    // RULE 4: CANCEL — 2 days before start date rule
    // Allowed for PENDING (not yet paid) or AWAITING_APPROVAL (paid)
    // ================================================================
    public void cancelRental(int rentalId, int custId) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (r.getCustomerId() != custId)
            throw new Exception("Not your rental.");
        if (!r.getStatus().equals("PENDING") && !r.getStatus().equals("AWAITING_APPROVAL"))
            throw new Exception("Cannot cancel a rental with status: " + r.getStatus());

        LocalDate startDate = parseDate(r.getStartDate());
        long daysUntilStart = ChronoUnit.DAYS.between(LocalDate.now(), startDate);
        if (daysUntilStart < 2)
            throw new Exception(
                    "Cannot cancel within 2 days of the start date (" + r.getStartDate() + ")." +
                            " Days until start: " + daysUntilStart + ".");

        r.setStatus("CANCELLED");
        r.setRemarks("Cancelled by customer.");
        Payment p = store.findPaymentByRentalId(rentalId);
        if (p != null && p.getStatus().equals("PAID")) {
            p.refund();
            System.out.println("  [OK] Payment refunded.");
        }
        store.saveAll();
        System.out.println("  [OK] RNT#" + rentalId + " CANCELLED.");
    }

    // ================================================================
    // ACTIVATE
    // ================================================================
    public void activateRental(int rentalId) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (!r.getStatus().equals("APPROVED"))
            throw new Exception("Must be APPROVED first.");
        r.setStatus("ACTIVE");
        store.saveAll();
        System.out.println("  [OK] RNT#" + rentalId + " is now ACTIVE.");
    }

    // ================================================================
    // RULE 5: EXTENSION REQUEST — customer submits, manager approves
    // ================================================================
    public void requestExtension(int rentalId, int custId, String newEndDate) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (r.getCustomerId() != custId)
            throw new Exception("Not your rental.");
        if (!r.isActive())
            throw new Exception("Only ACTIVE rentals can be extended.");
        if (r.isExtensionRequested())
            throw new Exception("You already have a pending extension request (to " +
                    r.getRequestedEndDate() + ").");

        LocalDate newEnd = parseDate(newEndDate);
        if (!newEnd.isAfter(parseDate(r.getEndDate())))
            throw new Exception("New end date must be after current end date (" + r.getEndDate() + ").");

        r.requestExtension(newEndDate);
        store.saveAll();
        System.out.printf("  [OK] Extension request to %s submitted. Awaiting manager approval.%n",
                newEndDate);
    }

    // ================================================================
    // APPROVE EXTENSION — manager/owner
    // ================================================================
    public void approveExtension(int rentalId, String note) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (!r.isExtensionRequested() || !r.getExtensionStatus().equals("PENDING"))
            throw new Exception("No pending extension request for RNT#" + rentalId + ".");

        String newEndDate = r.getRequestedEndDate();
        int newDays = daysBetween(r.getStartDate(), newEndDate);
        int extraDays = newDays - r.getDays();

        EquipmentItem item = store.findItemById(r.getItemId());
        if (item == null)
            throw new Exception("Equipment not found.");

        // Check date conflict for the extended period only
        checkDateConflict(r.getItemId(), r.getEndDate(), newEndDate,
                r.getQuantity(), r.getRentalId());

        double addBase = item.getDailyRate() * r.getQuantity() * extraDays;
        double addOp = 0;
        if (r.isNeedsOperator() && r.getOperatorId() > 0) {
            Operator op = store.findOperatorById(r.getOperatorId());
            if (op != null)
                addOp = op.getDailyRate() * extraDays;
        }

        r.approveExtension();
        r.extendRental(newEndDate, newDays);
        if (note != null && !note.isEmpty())
            r.setRemarks("Extension note: " + note);

        Payment p = store.findPaymentByRentalId(rentalId);
        if (p != null)
            p.addExtensionCharge(addBase, addOp);

        store.saveAll();
        System.out.printf("  [OK] Extension APPROVED. RNT#%d extended to %s. Extra charge: PHP %,.2f%n",
                rentalId, newEndDate, addBase + addOp);
    }

    // ================================================================
    // REJECT EXTENSION — manager/owner
    // ================================================================
    public void rejectExtension(int rentalId, String reason) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (!r.isExtensionRequested() || !r.getExtensionStatus().equals("PENDING"))
            throw new Exception("No pending extension request for RNT#" + rentalId + ".");
        r.rejectExtension(reason);
        store.saveAll();
        System.out.println("  [OK] Extension request REJECTED for RNT#" + rentalId + ".");
    }

    // ================================================================
    // RULE 6: CUSTOMER CONFIRMS JOB/DELIVERY DONE (Step 2 of 3)
    // ================================================================
    public void customerConfirmDone(int rentalId, int custId) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (r.getCustomerId() != custId)
            throw new Exception("Not your rental.");
        if (!r.isActive())
            throw new Exception("Rental is not currently active.");
        if (r.isCustomerConfirmedDone())
            throw new Exception("You have already confirmed this rental.");

        // Operator must have marked done first
        if (r.isNeedsOperator() && r.getOperatorId() > 0) {
            Operator op = store.findOperatorById(r.getOperatorId());
            if (op != null && !op.getWorkStatus().equals("JOB_DONE"))
                throw new Exception("Operator (" + op.getName() +
                        ") has not yet marked the job as DONE. Please wait.");
        }
        // Driver must have marked done first
        if (r.isNeedsDelivery()) {
            if (r.getAgentId() > 0) {
                DeliveryAgent ag = store.findAgentById(r.getAgentId());
                if (ag != null && !ag.getWorkStatus().equals("DELIVERED"))
                    throw new Exception("Delivery agent (" + ag.getName() +
                            ") has not yet marked delivery as DONE. Please wait.");
            } else if (r.getAgentId() < 0) {
                Operator op = store.findOperatorById(-r.getAgentId());
                if (op != null && !op.getWorkStatus().equals("JOB_DONE"))
                    throw new Exception("Operator-driver (" + op.getName() +
                            ") has not yet marked delivery as DONE. Please wait.");
            }
        }

        r.setCustomerConfirmedDone(true);
        store.saveAll();
        System.out.println("  [OK] You have confirmed the job/delivery is complete.");
        System.out.println("  The manager/owner will now finalise the return.");
    }

    // ================================================================
    // CONFIRM DELIVERY DONE — manager/owner (step 3 for delivery)
    // ================================================================
    public void confirmDeliveryDone(int rentalId) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("RNT#" + rentalId + " not found.");
        if (!r.isNeedsDelivery())
            throw new Exception("No delivery on this rental.");

        if (r.getAgentId() > 0) {
            DeliveryAgent ag = store.findAgentById(r.getAgentId());
            if (ag == null)
                throw new Exception("Agent not found.");
            if (!ag.getWorkStatus().equals("DELIVERED"))
                throw new Exception("Agent has NOT marked delivery done. Status: " + ag.getWorkStatus());
            ag.clearJob();
            System.out.println("  [OK] Delivery confirmed. " + ag.getName() + " is FREE.");
        } else if (r.getAgentId() < 0) {
            Operator op = store.findOperatorById(-r.getAgentId());
            if (op == null)
                throw new Exception("Operator-driver not found.");
            if (!op.getWorkStatus().equals("JOB_DONE"))
                throw new Exception("Operator has NOT marked done. Status: " + op.getWorkStatus());
            op.clearJob();
            System.out.println("  [OK] Delivery confirmed. " + op.getName() + " is FREE.");
        } else
            throw new Exception("No delivery agent assigned.");

        r.setAgentId(0);
        store.saveAll();
    }

    // ================================================================
    // CONFIRM OPERATOR DONE — manager/owner (step 3 for operator)
    // ================================================================
    public void confirmOperatorDone(int rentalId) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("RNT#" + rentalId + " not found.");
        if (!r.isNeedsOperator())
            throw new Exception("No operator on this rental.");
        if (r.getOperatorId() <= 0)
            throw new Exception("No operator assigned.");

        Operator op = store.findOperatorById(r.getOperatorId());
        if (op == null)
            throw new Exception("Operator not found.");
        if (!op.getWorkStatus().equals("JOB_DONE"))
            throw new Exception("Operator has NOT marked done. Status: " + op.getWorkStatus());

        op.clearJob();
        r.setOperatorId(0);
        store.saveAll();
        System.out.println("  [OK] Operator confirmed. " + op.getName() + " is FREE.");
    }

    // ================================================================
    // RETURN — manager finalises; customer must confirm first
    // ================================================================
    public void returnRental(int rentalId) throws Exception {
        Rental r = store.findRentalById(rentalId);
        if (r == null)
            throw new Exception("Rental not found.");
        if (!r.isActive())
            throw new Exception("Rental is not active.");

        boolean hasStaff = r.isNeedsOperator() || r.isNeedsDelivery();
        if (hasStaff && !r.isCustomerConfirmedDone())
            throw new Exception(
                    "Customer has not yet confirmed job/delivery completion. " +
                            "Customer must confirm first from their portal.");

        EquipmentItem item = store.findItemById(r.getItemId());
        if (item != null)
            item.returnUnits(r.getQuantity());

        if (r.getOperatorId() > 0) {
            Operator op = store.findOperatorById(r.getOperatorId());
            if (op != null)
                op.clearJob();
        }
        if (r.getAgentId() > 0) {
            DeliveryAgent ag = store.findAgentById(r.getAgentId());
            if (ag != null)
                ag.clearJob();
        } else if (r.getAgentId() < 0) {
            Operator op = store.findOperatorById(-r.getAgentId());
            if (op != null)
                op.clearJob();
        }
        r.setStatus("RETURNED");
        store.saveAll();
        System.out.println("  [OK] RNT#" + rentalId + " RETURNED. Stock and staff freed.");
    }

    // ================================================================
    // OVERDUE CHECK
    // ================================================================
    public void printOverdueRentals() {
        LocalDate today = LocalDate.now();
        boolean found = false;
        for (Rental r : store.getRentals()) {
            if (!r.isActive())
                continue;
            try {
                LocalDate end = LocalDate.parse(r.getEndDate(), DATE_FMT);
                if (end.isBefore(today)) {
                    long days = ChronoUnit.DAYS.between(end, today);
                    EquipmentItem item = store.findItemById(r.getItemId());
                    User cust = store.findUserById(r.getCustomerId());
                    System.out.printf(
                            "  *** OVERDUE *** RNT#%d | %s x%d | Customer: %s | %d day(s) overdue%n",
                            r.getRentalId(),
                            item != null ? item.getName() : "?", r.getQuantity(),
                            cust != null ? cust.getFullName() : "?", days);
                    found = true;
                }
            } catch (Exception ignored) {
            }
        }
        if (!found)
            System.out.println("  (no overdue rentals)");
    }

    public DataStore getStore() {
        return store;
    }
}