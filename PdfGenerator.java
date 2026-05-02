import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ================================================================
// PdfGenerator - generates PDF files using raw PDF 1.4 syntax
// NO external library needed - uses only java.io
// All PDFs saved to ./reports/ folder
//
// Supports:
//   - Payment Receipt PDF
//   - System Summary Report PDF
//   - Payment / Revenue Report PDF
//   - Monthly Revenue Report PDF
//   - Item Usage Report PDF
//   - Full Rental List PDF
//   - Operator Status Report PDF
//   - Delivery Agent Status Report PDF
// ================================================================
public class PdfGenerator {

    private static final String REPORTS_DIR = "reports";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FILE_FMT = DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");

    // ---- ensure reports folder exists ----
    public static void init() {
        new File(REPORTS_DIR).mkdirs();
    }

    // ================================================================
    // PAYMENT RECEIPT PDF - Full Details
    // ================================================================
    public static String receiptPdf(Payment pay, Rental r,
            EquipmentItem item, User customer) {
        String filename = REPORTS_DIR + "/receipt_PAY" + pay.getPaymentId() +
                "_" + LocalDateTime.now().format(FILE_FMT) + ".pdf";

        List<String> lines = new ArrayList<>();

        // ---- Company Header ----
        lines.add("==========================================================");
        lines.add("          BUILDRIGHT CONSTRUCTION EQUIPMENT RENTAL");
        lines.add("              Head Office, Manila, Philippines");
        lines.add("         Tel: 09XX-XXX-XXXX | info@buildright.ph");
        lines.add("==========================================================");
        lines.add("                   OFFICIAL PAYMENT RECEIPT");
        lines.add("==========================================================");
        lines.add("");

        // ---- Receipt Meta ----
        lines.add(String.format("  Receipt No.     : PAY#%d", pay.getPaymentId()));
        lines.add(String.format("  Rental Ref      : RNT#%d", r.getRentalId()));
        lines.add(String.format("  Generated At    : %s", LocalDateTime.now().format(FMT)));
        lines.add(String.format("  Rental Status   : %s", r.getStatus()));
        lines.add("");

        // ---- Customer Information ----
        lines.add("  ------ CUSTOMER INFORMATION ------");
        if (customer != null) {
            lines.add(String.format("  Name            : %s", customer.getFullName()));
            lines.add(String.format("  Username        : %s", customer.getUsername()));
            lines.add(String.format("  Email           : %s", customer.getEmail()));
            lines.add(String.format("  Contact         : %s", customer.getContact()));
            lines.add(String.format("  Address         : %s", customer.getAddress()));
        } else {
            lines.add("  Customer        : N/A");
        }
        lines.add("");

        // ---- Equipment Information ----
        lines.add("  ------ EQUIPMENT INFORMATION ------");
        if (item != null) {
            lines.add(String.format("  Equipment       : %s", item.getName()));
            lines.add(String.format("  Category        : %s", item.getCategory()));
            lines.add(String.format("  Type            : %s", item.getType()));
            lines.add(String.format("  Daily Rate      : PHP %,.2f / day", item.getDailyRate()));
            lines.add(String.format("  Description     : %s", item.getDescription()));
        }
        lines.add(String.format("  Quantity Rented : %d unit(s)", r.getQuantity()));
        lines.add("");

        // ---- Rental Period ----
        lines.add("  ------ RENTAL PERIOD ------");
        lines.add(String.format("  Start Date      : %s", r.getStartDate()));
        lines.add(String.format("  End Date        : %s", r.getEndDate()));
        lines.add(String.format("  Duration        : %d day(s)", r.getDays()));
        lines.add(String.format("  Submitted At    : %s", r.getCreatedAtStr()));
        lines.add("");

        // ---- Operator Information (if assigned) ----
        // Note: operator/agent objects passed via store — not available here directly
        // so we show IDs and status flags
        if (r.isNeedsOperator()) {
            lines.add("  ------ OPERATOR ------");
            lines.add(String.format("  Operator Req.   : YES"));
            if (r.getOperatorId() > 0)
                lines.add(String.format("  Operator ID     : OP#%d", r.getOperatorId()));
            else
                lines.add("  Operator        : To be assigned");
            lines.add("");
        }

        // ---- Delivery Information (if requested) ----
        if (r.isNeedsDelivery()) {
            lines.add("  ------ DELIVERY INFORMATION ------");
            lines.add(String.format("  Delivery Req.   : YES"));
            lines.add(String.format("  Delivery Addr.  : %s", r.getDeliveryAddress()));
            if (r.getAgentId() != -1)
                lines.add(String.format("  Driver/Agent ID : DRV#%d", Math.abs(r.getAgentId())));
            else
                lines.add("  Driver          : To be assigned");
            lines.add("");
        }

        // ---- Cost Breakdown ----
        lines.add("  ------ COST BREAKDOWN ------");
        lines.add(String.format("  Base Rental     : PHP %,15.2f", pay.getBaseAmount()));
        if (pay.getOperatorFee() > 0)
            lines.add(String.format("  Operator Fee    : PHP %,15.2f", pay.getOperatorFee()));
        if (pay.getDeliveryFee() > 0)
            lines.add(String.format("  Delivery Fee    : PHP %,15.2f", pay.getDeliveryFee()));
        lines.add("  ----------------------------------------");
        lines.add(String.format("  TOTAL AMOUNT    : PHP %,15.2f", pay.getTotalAmount()));
        lines.add("");

        // ---- Payment Details ----
        lines.add("  ------ PAYMENT DETAILS ------");
        lines.add(String.format("  Payment Status  : %s", pay.getStatus()));
        if (!pay.getMethod().isEmpty()) {
            lines.add(String.format("  Payment Method  : %s", pay.getMethod()));
            lines.add(String.format("  Reference No.   : %s", pay.getReferenceNo()));
            lines.add(String.format("  Date Paid       : %s", pay.getPaymentDate()));
            lines.add(String.format("  Recorded At     : %s", pay.getUpdatedAtStr()));
        } else {
            lines.add("  Payment         : NOT YET PAID");
        }
        lines.add("");

        // ---- Remarks ----
        if (r.getRemarks() != null && !r.getRemarks().isEmpty()) {
            lines.add("  ------ REMARKS ------");
            lines.add(String.format("  %s", r.getRemarks()));
            lines.add("");
        }

        // ---- Audit Trail (last 5 events) ----
        if (r.getAuditLog() != null && !r.getAuditLog().isEmpty()) {
            lines.add("  ------ RECENT ACTIVITY ------");
            List<String> log = r.getAuditLog();
            int start = Math.max(0, log.size() - 5);
            for (int i = start; i < log.size(); i++) {
                lines.add("  " + log.get(i));
            }
            lines.add("");
        }

        // ---- Footer ----
        lines.add("==========================================================");
        lines.add("       Thank you for choosing BuildRight!");
        lines.add("  This is an official receipt. Please keep for your records.");
        lines.add("       For inquiries: 09XX-XXX-XXXX | info@buildright.ph");
        lines.add("==========================================================");

        writePdf(filename, "PAYMENT RECEIPT - PAY#" + pay.getPaymentId(), lines);
        return filename;
    }

    // ================================================================
    // TOOL SALE RECEIPT PDF
    // Generated when a customer buys a tool (not a rental)
    // ================================================================
    public static String salePdf(EquipmentItem item, User customer,
            int qty, double total,
            String method, String ref,
            String purchaseDate,
            boolean needsDelivery, String deliveryAddr,
            double deliveryFee) {
        String filename = REPORTS_DIR + "/sale_receipt_" +
                customer.getUserId() + "_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";

        List<String> lines = new ArrayList<>();

        // ---- Company Header ----
        lines.add("==========================================================");
        lines.add("          BUILDRIGHT CONSTRUCTION EQUIPMENT RENTAL");
        lines.add("              Head Office, Manila, Philippines");
        lines.add("         Tel: 09XX-XXX-XXXX | info@buildright.ph");
        lines.add("==========================================================");
        lines.add("                 OFFICIAL SALES RECEIPT");
        lines.add("==========================================================");
        lines.add("");

        // ---- Receipt Meta ----
        lines.add("  Receipt Type    : TOOL PURCHASE");
        lines.add(String.format("  Generated At    : %s", LocalDateTime.now().format(FMT)));
        lines.add(String.format("  Purchase Date   : %s", purchaseDate));
        lines.add("");

        // ---- Customer Information ----
        lines.add("  ------ CUSTOMER INFORMATION ------");
        lines.add(String.format("  Name            : %s", customer.getFullName()));
        lines.add(String.format("  Username        : %s", customer.getUsername()));
        lines.add(String.format("  Email           : %s", customer.getEmail()));
        lines.add(String.format("  Contact         : %s", customer.getContact()));
        lines.add(String.format("  Address         : %s", customer.getAddress()));
        lines.add("");

        // ---- Item Information ----
        lines.add("  ------ ITEM PURCHASED ------");
        lines.add(String.format("  Item Name       : %s", item.getName()));
        lines.add(String.format("  Category        : %s", item.getCategory()));
        lines.add(String.format("  Type            : %s", item.getType()));
        lines.add(String.format("  Description     : %s", item.getDescription()));
        lines.add(String.format("  Unit Price      : PHP %,.2f", item.getSalePrice()));
        lines.add(String.format("  Quantity Bought : %d unit(s)", qty));
        lines.add("");

        // ---- Delivery Information ----
        if (needsDelivery) {
            lines.add("  ------ DELIVERY INFORMATION ------");
            lines.add("  Delivery        : YES - Requested");
            lines.add(String.format("  Delivery To     : %s", deliveryAddr));
            lines.add(String.format("  Delivery Fee    : PHP %,.2f", deliveryFee));
            lines.add("");
        }

        // ---- Payment Details ----
        lines.add("  ------ PAYMENT DETAILS ------");
        lines.add(String.format("  Unit Price      : PHP %,.2f", item.getSalePrice()));
        lines.add(String.format("  Quantity        : %d unit(s)", qty));
        double itemTotal = item.getSalePrice() * qty;
        lines.add(String.format("  Items Total     : PHP %,.2f", itemTotal));
        if (needsDelivery && deliveryFee > 0)
            lines.add(String.format("  Delivery Fee    : PHP %,.2f", deliveryFee));
        lines.add("  ----------------------------------------");
        lines.add(String.format("  TOTAL PAID      : PHP %,.2f", total));
        lines.add(String.format("  Payment Method  : %s", method));
        lines.add(String.format("  Reference No.   : %s", ref));
        lines.add(String.format("  Date of Payment : %s", purchaseDate));
        lines.add("");

        // ---- Footer ----
        lines.add("==========================================================");
        lines.add("       Thank you for your purchase from BuildRight!");
        lines.add("  This is an official receipt. Please keep for your records.");
        lines.add("       For inquiries: 09XX-XXX-XXXX | info@buildright.ph");
        lines.add("==========================================================");

        writePdf(filename, "SALES RECEIPT - " + item.getName(), lines);
        return filename;
    }

    public static String summaryPdf(DataStore store, RentalService svc) {
        String filename = REPORTS_DIR + "/summary_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";
        List<String> lines = new ArrayList<>();
        lines.add("BuildRight Construction Equipment Rental");
        lines.add("SYSTEM SUMMARY REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(FMT));
        lines.add("==========================================");
        lines.add(String.format("%-38s: %d", "Available equipment types",
                store.countAvailableItems()));
        lines.add(String.format("%-38s: %d", "Pending (unpaid) requests",
                store.countRentalsByStatus("PENDING")));
        lines.add(String.format("%-38s: %d", "Awaiting Approval (paid)",
                store.countRentalsByStatus("AWAITING_APPROVAL")));
        lines.add(String.format("%-38s: %d", "Approved rentals",
                store.countRentalsByStatus("APPROVED")));
        lines.add(String.format("%-38s: %d", "Active rentals",
                store.countRentalsByStatus("ACTIVE")));
        lines.add(String.format("%-38s: %d", "Returned (completed)",
                store.countRentalsByStatus("RETURNED")));
        lines.add(String.format("%-38s: %d", "Rejected",
                store.countRentalsByStatus("REJECTED")));
        lines.add(String.format("%-38s: %d", "Cancelled",
                store.countRentalsByStatus("CANCELLED")));
        lines.add("------------------------------------------");
        lines.add("OVERDUE ACTIVE RENTALS:");
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter dateFmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        boolean anyOverdue = false;
        for (Rental r : store.getRentals()) {
            if (!r.isActive())
                continue;
            try {
                java.time.LocalDate end = java.time.LocalDate.parse(r.getEndDate(), dateFmt);
                if (end.isBefore(today)) {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(end, today);
                    EquipmentItem item = store.findItemById(r.getItemId());
                    User cust = store.findUserById(r.getCustomerId());
                    lines.add("  RNT#" + r.getRentalId() + " | " +
                            (item != null ? item.getName() : "?") + " | " +
                            (cust != null ? cust.getFullName() : "?") + " | " +
                            days + " day(s) overdue");
                    anyOverdue = true;
                }
            } catch (Exception ignored) {
            }
        }
        if (!anyOverdue)
            lines.add("  (No overdue rentals)");
        writePdf(filename, "SYSTEM SUMMARY REPORT", lines);
        return filename;
    }

    // ================================================================
    // PAYMENT / REVENUE REPORT PDF
    // ================================================================
    public static String paymentReportPdf(DataStore store) {
        String filename = REPORTS_DIR + "/payment_report_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";
        List<String> lines = new ArrayList<>();
        lines.add("BuildRight Construction Equipment Rental");
        lines.add("PAYMENT / REVENUE REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(FMT));
        lines.add("==========================================");
        double revenue = 0;
        for (Payment p : store.getPayments()) {
            lines.add(String.format("PAY#%-3d | RNT#%-4d | PHP%,12.2f | %-9s | %s",
                    p.getPaymentId(), p.getRentalId(), p.getTotalAmount(),
                    p.getStatus(), p.getMethod().isEmpty() ? "UNPAID" : p.getMethod()));
            if (p.getStatus().equals("PAID"))
                revenue += p.getTotalAmount();
        }
        lines.add("------------------------------------------");
        lines.add(String.format("Total Revenue Collected : PHP %,.2f", revenue));
        writePdf(filename, "PAYMENT REPORT", lines);
        return filename;
    }

    // ================================================================
    // MONTHLY REVENUE REPORT PDF
    // ================================================================
    public static String monthlyRevenuePdf(DataStore store) {
        String filename = REPORTS_DIR + "/monthly_revenue_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";
        List<String> lines = new ArrayList<>();
        lines.add("BuildRight Construction Equipment Rental");
        lines.add("MONTHLY REVENUE REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(FMT));
        lines.add("==========================================");
        Map<String, Double> monthly = new LinkedHashMap<>();
        for (Payment p : store.getPayments()) {
            if (!p.getStatus().equals("PAID"))
                continue;
            String[] pts = p.getPaymentDate().split("/");
            if (pts.length < 3)
                continue;
            String key = pts[1] + "/" + pts[2];
            monthly.merge(key, p.getTotalAmount(), Double::sum);
        }
        if (monthly.isEmpty()) {
            lines.add("(No paid payments recorded yet)");
        } else {
            double total = 0;
            for (Map.Entry<String, Double> e : monthly.entrySet()) {
                lines.add(String.format("%-12s : PHP %,.2f", e.getKey(), e.getValue()));
                total += e.getValue();
            }
            lines.add("------------------------------------------");
            lines.add(String.format("GRAND TOTAL  : PHP %,.2f", total));
        }
        writePdf(filename, "MONTHLY REVENUE REPORT", lines);
        return filename;
    }

    // ================================================================
    // ITEM USAGE REPORT PDF
    // ================================================================
    public static String itemUsagePdf(DataStore store) {
        String filename = REPORTS_DIR + "/item_usage_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";
        List<String> lines = new ArrayList<>();
        lines.add("BuildRight Construction Equipment Rental");
        lines.add("ITEM USAGE REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(FMT));
        lines.add("==========================================");
        Map<Integer, Long> countMap = new LinkedHashMap<>();
        for (Rental r : store.getRentals()) {
            if (!r.getStatus().equals("RETURNED"))
                continue;
            countMap.merge(r.getItemId(), 1L, Long::sum);
        }
        if (countMap.isEmpty()) {
            lines.add("(No completed rentals yet)");
        } else {
            // sort by count descending
            countMap.entrySet().stream()
                    .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                    .forEach(e -> {
                        EquipmentItem it = store.findItemById(e.getKey());
                        lines.add(String.format("%-26s : %d completed rental(s)",
                                it != null ? it.getName() : "Item#" + e.getKey(), e.getValue()));
                    });
        }
        writePdf(filename, "ITEM USAGE REPORT", lines);
        return filename;
    }

    // ================================================================
    // RENTAL LIST PDF (all or filtered by status)
    // ================================================================
    public static String rentalListPdf(DataStore store, String statusFilter) {
        String label = statusFilter == null ? "ALL" : statusFilter;
        String filename = REPORTS_DIR + "/rentals_" + label + "_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";
        List<String> lines = new ArrayList<>();
        lines.add("BuildRight Construction Equipment Rental");
        lines.add("RENTAL LIST REPORT  [" + label + "]");
        lines.add("Generated: " + LocalDateTime.now().format(FMT));
        lines.add("==========================================");
        boolean any = false;
        for (Rental r : store.getRentals()) {
            if (statusFilter != null && !r.getStatus().equalsIgnoreCase(statusFilter))
                continue;
            EquipmentItem item = store.findItemById(r.getItemId());
            User cust = store.findUserById(r.getCustomerId());
            lines.add(String.format("RNT#%-3d | %-20s x%d | %s to %s",
                    r.getRentalId(),
                    item != null ? item.getName() : "?", r.getQuantity(),
                    r.getStartDate(), r.getEndDate()));
            lines.add(String.format("        Status: %-16s | Customer: %s",
                    r.getStatus(), cust != null ? cust.getFullName() : "?"));
            if (r.isNeedsOperator() && r.getOperatorId() > 0) {
                Operator op = store.findOperatorById(r.getOperatorId());
                lines.add("        Operator: " + (op != null ? op.getName() : "?") +
                        " [" + (op != null ? op.getWorkStatus() : "?") + "]");
            }
            if (r.isNeedsDelivery()) {
                lines.add("        Delivery to: " + r.getDeliveryAddress());
                if (r.getAgentId() > 0) {
                    DeliveryAgent ag = store.findAgentById(r.getAgentId());
                    lines.add("        Driver: " + (ag != null ? ag.getName() : "?") +
                            " [" + (ag != null ? ag.getWorkStatus() : "?") + "]");
                }
            }
            lines.add("        Customer confirmed: " + (r.isCustomerConfirmedDone() ? "YES" : "NO"));
            if (!r.getRemarks().isEmpty())
                lines.add("        Remarks: " + r.getRemarks());
            lines.add("  --");
            any = true;
        }
        if (!any)
            lines.add("(No rentals found)");
        writePdf(filename, "RENTAL LIST [" + label + "]", lines);
        return filename;
    }

    // ================================================================
    // OPERATOR STATUS REPORT PDF
    // ================================================================
    public static String operatorReportPdf(DataStore store) {
        String filename = REPORTS_DIR + "/operators_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";
        List<String> lines = new ArrayList<>();
        lines.add("BuildRight Construction Equipment Rental");
        lines.add("OPERATOR STATUS REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(FMT));
        lines.add("==========================================");
        for (Operator op : store.getOperators()) {
            lines.add(String.format("OP#%-3d | %-20s | Spec: %-12s | PHP%,.2f/day",
                    op.getOperatorId(), op.getName(), op.getSpecialization(), op.getDailyRate()));
            lines.add(String.format("       Status: %-14s | Available: %s",
                    op.getWorkStatus(), op.isAvailable() ? "YES" : "NO"));
            if (op.getAssignedRentalId() != -1)
                lines.add("       Job: RNT#" + op.getAssignedRentalId() +
                        " as " + op.getAssignedRole());
            lines.add("  --");
        }
        if (store.getOperators().isEmpty())
            lines.add("(No operators registered)");
        writePdf(filename, "OPERATOR STATUS REPORT", lines);
        return filename;
    }

    // ================================================================
    // DELIVERY AGENT STATUS REPORT PDF
    // ================================================================
    public static String agentReportPdf(DataStore store) {
        String filename = REPORTS_DIR + "/agents_" +
                LocalDateTime.now().format(FILE_FMT) + ".pdf";
        List<String> lines = new ArrayList<>();
        lines.add("BuildRight Construction Equipment Rental");
        lines.add("DELIVERY AGENT STATUS REPORT");
        lines.add("Generated: " + LocalDateTime.now().format(FMT));
        lines.add("==========================================");
        for (DeliveryAgent ag : store.getAgents()) {
            lines.add(String.format("DRV#%-3d | %-20s | Vehicle: %-10s | PHP%,.2f/day",
                    ag.getAgentId(), ag.getName(), ag.getVehicleType(), ag.getDailyRate()));
            lines.add(String.format("        Status: %-14s | Available: %s",
                    ag.getWorkStatus(), ag.isAvailable() ? "YES" : "NO"));
            if (ag.getAssignedRentalId() != -1)
                lines.add("        Delivery: RNT#" + ag.getAssignedRentalId());
            lines.add("  --");
        }
        if (store.getAgents().isEmpty())
            lines.add("(No delivery agents registered)");
        writePdf(filename, "DELIVERY AGENT STATUS REPORT", lines);
        return filename;
    }

    // ================================================================
    // CORE: BUILD AND WRITE PDF FILE
    // Uses raw PDF 1.4 syntax — no external library needed
    // Font: Helvetica (built-in PDF Type1 font)
    // Page size: A4 (595 x 842 points)
    // NOTE: Uses INTEGER Y positions to avoid Java float precision
    // issues that cause /Length mismatches in strict PDF readers
    // ================================================================
    private static void writePdf(String filename, String title, List<String> lines) {
        try {
            init();
            byte[] pdfBytes = buildPdfBytes(title, lines);
            try (FileOutputStream fos = new FileOutputStream(filename)) {
                fos.write(pdfBytes);
            }
        } catch (Exception e) {
            System.out.println("  [PDF ERROR] " + e.getMessage());
        }
    }

    private static byte[] buildPdfBytes(String title, List<String> bodyLines) throws Exception {
        // Use INTEGER coordinates — avoids Java float precision bugs
        // Use Tm (text matrix) for ABSOLUTE positioning — Td is relative and
        // causes all lines after the first to render off-page
        // Tm syntax: 1 0 0 1 x y Tm → places cursor at absolute (x, y)
        final int marginLeft = 40;
        final int marginTop = 800;
        final int lineH = 14;
        final int titleSize = 13;
        final int bodySize = 10;
        final int bottomY = 50;

        // ── Build one content stream per page ──────────────────────
        List<byte[]> pageStreams = new ArrayList<>();
        StringBuilder cs = new StringBuilder();
        int y = marginTop;

        // Title — use Tm for absolute position
        cs.append("BT\n");
        cs.append("/F1 ").append(titleSize).append(" Tf\n");
        cs.append("1 0 0 1 ").append(marginLeft).append(" ").append(y).append(" Tm\n");
        cs.append("(").append(escPdf(title)).append(") Tj\n");
        y -= lineH + 6; // extra gap after title

        // Body lines — each line uses Tm for its own absolute Y
        cs.append("/F1 ").append(bodySize).append(" Tf\n");
        for (String line : bodyLines) {
            if (y < bottomY) {
                cs.append("ET\n");
                pageStreams.add(cs.toString().getBytes("ISO-8859-1"));
                cs = new StringBuilder();
                y = marginTop;
                cs.append("BT\n");
                cs.append("/F1 ").append(bodySize).append(" Tf\n");
            }
            // Tm sets ABSOLUTE text position — safe regardless of previous position
            cs.append("1 0 0 1 ").append(marginLeft).append(" ").append(y).append(" Tm\n");
            cs.append("(").append(escPdf(line)).append(") Tj\n");
            y -= lineH;
        }
        cs.append("ET\n");
        pageStreams.add(cs.toString().getBytes("ISO-8859-1"));

        int numPages = pageStreams.size();
        int firstPageObj = 4;
        int totalObjs = 3 + numPages * 2;

        // ── Write body, tracking exact byte offsets ─────────────────
        byte[] header = "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n".getBytes("ISO-8859-1");
        int[] offsets = new int[totalObjs];
        ByteArrayOutputStream body = new ByteArrayOutputStream();

        // obj 1 — catalog
        offsets[0] = header.length + body.size();
        writeStr(body, "1 0 obj\n<</Type /Catalog /Pages 2 0 R>>\nendobj\n");

        // obj 2 — pages
        StringBuilder kids = new StringBuilder("[");
        for (int i = 0; i < numPages; i++)
            kids.append(firstPageObj + i * 2).append(" 0 R ");
        kids.append("]");
        offsets[1] = header.length + body.size();
        writeStr(body, "2 0 obj\n<</Type /Pages /Kids " + kids
                + " /Count " + numPages + ">>\nendobj\n");

        // obj 3 — font
        offsets[2] = header.length + body.size();
        writeStr(body, "3 0 obj\n<</Type /Font /Subtype /Type1"
                + " /BaseFont /Helvetica /Encoding /WinAnsiEncoding>>\nendobj\n");

        // page + stream objects
        for (int i = 0; i < numPages; i++) {
            int pageObjNum = firstPageObj + i * 2;
            int contentObjNum = firstPageObj + i * 2 + 1;
            byte[] sd = pageStreams.get(i);

            offsets[pageObjNum - 1] = header.length + body.size();
            writeStr(body, pageObjNum + " 0 obj\n"
                    + "<</Type /Page /Parent 2 0 R"
                    + " /MediaBox [0 0 595 842]"
                    + " /Contents " + contentObjNum + " 0 R"
                    + " /Resources <</Font <</F1 3 0 R>>>>>>\n"
                    + "endobj\n");

            // /Length must equal sd.length EXACTLY — no extra newlines
            offsets[contentObjNum - 1] = header.length + body.size();
            writeStr(body, contentObjNum + " 0 obj\n"
                    + "<</Length " + sd.length + ">>\nstream\n");
            body.write(sd);
            writeStr(body, "endstream\nendobj\n");
        }

        // ── xref table ─────────────────────────────────────────────
        int xrefOffset = header.length + body.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 ").append(totalObjs + 1).append("\n");
        xref.append("0000000000 65535 f \n");
        for (int i = 0; i < totalObjs; i++)
            xref.append(String.format("%010d 00000 n \n", offsets[i]));
        xref.append("trailer\n<</Size ").append(totalObjs + 1)
                .append(" /Root 1 0 R>>\n");
        xref.append("startxref\n").append(xrefOffset).append("\n%%EOF\n");

        // ── Assemble ────────────────────────────────────────────────
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        pdf.write(header);
        pdf.write(body.toByteArray());
        pdf.write(xref.toString().getBytes("ISO-8859-1"));
        return pdf.toByteArray();
    }

    private static void writeStr(OutputStream out, String s) throws Exception {
        out.write(s.getBytes("ISO-8859-1"));
    }

    private static void write(OutputStream out, String s) throws Exception {
        out.write(s.getBytes("ISO-8859-1"));
    }

    // Escape special PDF string characters
    private static String escPdf(String s) {
        if (s == null)
            return "";
        return s.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replace("\r", "")
                .replace("\n", " ");
    }
}