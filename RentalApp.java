import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

// ================================================================
// RentalApp - main entry point, all role menus
// NEW FEATURES: search, overdue alerts, cancel rental,
//               audit log view, monthly revenue, item usage report,
//               profile update, backup listing, last-updated timestamps
// ================================================================
public class RentalApp {
    private DataStore store;
    private RentalService svc;
    private InputValidator inp;
    private User me;

    public RentalApp() {
        Scanner sc = new Scanner(System.in);
        store = new DataStore();
        svc = new RentalService(store);
        inp = new InputValidator(sc);
    }

    public static void main(String[] args) {
        new RentalApp().run();
    }

    private void run() {
        printBanner();
        while (true)
            mainMenu();
    }

    private void printBanner() {
        System.out.println("\n");
        System.out.println("  +================================================================+");
        System.out.println("  |     BUILDRIGHT CONSTRUCTION EQUIPMENT RENTAL SYSTEM  v4        |");
        System.out.println("  |     With File Persistence · Timestamps · Full Audit Trail      |");
        System.out.println("  +================================================================+");
        System.out.printf("  |     Today: %-54s|%n",
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
        System.out.println("  +================================================================+");
    }

    // ── MAIN MENU ──────────────────────────────────────────────────
    private void mainMenu() {
        inp.printHeader("MAIN MENU");
        System.out.println("  [1] Login");
        System.out.println("  [2] Register as Customer");
        System.out.println("  [0] Exit");
        int c = inp.readMenuChoice(2);
        if (c == 1)
            doLogin();
        else if (c == 2)
            doRegister();
        else {
            System.out.println("\n  Goodbye!\n");
            System.exit(0);
        }
    }

    // ── LOGIN ──────────────────────────────────────────────────────
    private void doLogin() {
        inp.printHeader("LOGIN");
        String uname = inp.readString("Username : ");
        String pass = inp.readPassword("Password : ");
        User u = store.findUserByUsername(uname);
        if (u == null || !u.authenticate(pass)) {
            System.out.println("\n  [!] Invalid credentials or account inactive.");
            inp.pause();
            return;
        }
        me = u;
        System.out.printf("%n  Welcome, %s!  [ Role: %s ]  [ Last updated: %s ]%n",
                me.getFullName(), me.getRole(), me.getUpdatedAtStr());
        inp.pause();
        switch (me.getRole()) {
            case "OWNER":
                ownerMenu();
                break;
            case "MANAGER":
                managerMenu();
                break;
            case "CUSTOMER":
                customerMenu();
                break;
            case "OPERATOR":
                operatorMenu();
                break;
            case "DRIVER":
                driverMenu();
                break;
        }
    }

    // ── CUSTOMER SELF-REGISTRATION ─────────────────────────────────
    private void doRegister() {
        inp.printHeader("CUSTOMER REGISTRATION");
        String username;
        String password;
        String fullName;
        String email;
        String contact;
        String address;

        while (true) {
            username = inp.readString("Username (4-20 letters/digits/_): ");
            if (!inp.isValidUsername(username)) {
                System.out.println("  [!] 4-20 alphanumeric/_");
                continue;
            }
            if (store.findUserByUsername(username) != null) {
                System.out.println("  [!] Username taken.");
                continue;
            }
            break;
        }
        while (true) {
            password = inp.readPassword("Password (min 6 chars): ");
            if (!inp.isValidPassword(password))
                System.out.println("  [!] Min 6 characters.");
            else
                break;
        }
        fullName = inp.readString("Full name: ");
        while (true) {
            email = inp.readString("Email address: ");
            if (!inp.isValidEmail(email)) {
                System.out.println("  [!] Invalid email.");
                continue;
            }
            if (store.findUserByEmail(email) != null) {
                System.out.println("  [!] Email already registered.");
                continue;
            }
            break;
        }
        while (true) {
            contact = inp.readString("Mobile (09XXXXXXXXX): ");
            if (!inp.isValidContact(contact))
                System.out.println("  [!] 11 digits starting with 09.");
            else
                break;
        }
        address = inp.readString("Address: ");
        store.addUser(new User(username, password, "CUSTOMER", fullName, email, contact, address));
        System.out.println("\n  [OK] Registered! You may now log in.");
        inp.pause();
    }

    // ══════════════════════════════════════════════════════════════
    // OWNER MENU
    // ══════════════════════════════════════════════════════════════
    private void ownerMenu() {
        boolean on = true;
        while (on) {
            inp.printHeader("OWNER PANEL  [" + me.getUsername() + "]");
            System.out.println("  -- INVENTORY --");
            System.out.println("  [1]  Add Equipment");
            System.out.println("  [2]  Update Equipment");
            System.out.println("  [3]  Adjust Stock");
            System.out.println("  [4]  Deactivate Equipment");
            System.out.println("  [5]  View Full Inventory");
            System.out.println("  [6]  Search Equipment");
            System.out.println("  [7]  Set Tool For Sale / Update Sale Price");
            System.out.println("  -- RENTALS --");
            System.out.println("  [8]  View All Rentals");
            System.out.println("  [9]  Approve / Reject Rental (paid/AWAITING_APPROVAL only)");
            System.out.println("  [10] Mark Rental Active");
            System.out.println("  [11] Confirm Equipment Returned (restores stock + frees staff)");
            System.out.println("  [12] View Overdue Rentals");
            System.out.println("  [13] View Rental Audit Log");
            System.out.println("  [14] Approve / Reject Extension Request");
            System.out.println("  -- STAFF --");
            System.out.println("  [15] Add Manager");
            System.out.println("  [16] Add Operator");
            System.out.println("  [17] Add Delivery Agent");
            System.out.println("  [18] View All Users");
            System.out.println("  [19] Deactivate User");
            System.out.println("  [20] View Operators");
            System.out.println("  [21] View Delivery Agents");
            System.out.println("  -- REPORTS --");
            System.out.println("  [22] System Summary");
            System.out.println("  [23] Payment / Revenue Report");
            System.out.println("  [24] Monthly Revenue Report");
            System.out.println("  [25] Item Usage Report");
            System.out.println("  [26] List Backups");
            System.out.println("  [0]  Logout");
            switch (inp.readMenuChoice(26)) {
                case 1:
                    doAddEquipment();
                    break;
                case 2:
                    doUpdateEquipment();
                    break;
                case 3:
                    doAdjustStock();
                    break;
                case 4:
                    doDeactivateItem();
                    break;
                case 5:
                    doViewInventory();
                    break;
                case 6:
                    doSearchItems();
                    break;
                case 7:
                    doSetToolForSale();
                    break;
                case 8:
                    doViewAllRentals();
                    break;
                case 9:
                    doApproveReject();
                    break;
                case 10:
                    doActivateRental();
                    break;
                case 11:
                    doReturnRental();
                    break;
                case 12:
                    doOverdue();
                    break;
                case 13:
                    doAuditLog();
                    break;
                case 14:
                    doExtensionApproval();
                    break;
                case 15:
                    doAddStaff("MANAGER");
                    break;
                case 16:
                    doAddOperator();
                    break;
                case 17:
                    doAddAgent();
                    break;
                case 18:
                    doViewUsers();
                    break;
                case 19:
                    doDeactivateUser();
                    break;
                case 20:
                    doViewOperators();
                    break;
                case 21:
                    doViewAgents();
                    break;
                case 22:
                    doSummary();
                    break;
                case 23:
                    doPaymentReport();
                    break;
                case 24:
                    doMonthlyRevenue();
                    break;
                case 25:
                    doItemUsage();
                    break;
                case 26:
                    doBackups();
                    break;
                case 0:
                    on = false;
                    me = null;
                    System.out.println("\n  Logged out.");
                    break;
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // MANAGER MENU
    // ══════════════════════════════════════════════════════════════
    private void managerMenu() {
        boolean on = true;
        while (on) {
            inp.printHeader("MANAGER PANEL  [" + me.getUsername() + "]");
            System.out.println("  [1]  Add Equipment");
            System.out.println("  [2]  Update Equipment");
            System.out.println("  [3]  Adjust Stock");
            System.out.println("  [4]  View Inventory");
            System.out.println("  [5]  Search Equipment");
            System.out.println("  [6]  Set Tool For Sale / Update Sale Price");
            System.out.println("  [7]  View All Rentals");
            System.out.println("  [8]  Approve / Reject Rental (paid/AWAITING_APPROVAL only)");
            System.out.println("  [9]  Mark Rental Active");
            System.out.println("  [10] Confirm Equipment Returned (restores stock + frees staff)");
            System.out.println("  [11] View Overdue Rentals");
            System.out.println("  [12] View Rental Audit Log");
            System.out.println("  [13] Approve / Reject Extension Request");
            System.out.println("  [14] Add Operator");
            System.out.println("  [15] Add Delivery Agent");
            System.out.println("  [16] View Operators");
            System.out.println("  [17] View Delivery Agents");
            System.out.println("  [18] Search Customers");
            System.out.println("  [19] Monthly Revenue Report");
            System.out.println("  [0]  Logout");
            switch (inp.readMenuChoice(19)) {
                case 1:
                    doAddEquipment();
                    break;
                case 2:
                    doUpdateEquipment();
                    break;
                case 3:
                    doAdjustStock();
                    break;
                case 4:
                    doViewInventory();
                    break;
                case 5:
                    doSearchItems();
                    break;
                case 6:
                    doSetToolForSale();
                    break;
                case 7:
                    doViewAllRentals();
                    break;
                case 8:
                    doApproveReject();
                    break;
                case 9:
                    doActivateRental();
                    break;
                case 10:
                    doReturnRental();
                    break;
                case 11:
                    doOverdue();
                    break;
                case 12:
                    doAuditLog();
                    break;
                case 13:
                    doExtensionApproval();
                    break;
                case 14:
                    doAddOperator();
                    break;
                case 15:
                    doAddAgent();
                    break;
                case 16:
                    doViewOperators();
                    break;
                case 17:
                    doViewAgents();
                    break;
                case 18:
                    doSearchCustomers();
                    break;
                case 19:
                    doMonthlyRevenue();
                    break;
                case 0:
                    on = false;
                    me = null;
                    System.out.println("\n  Logged out.");
                    break;
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // CUSTOMER MENU
    // ══════════════════════════════════════════════════════════════
    private void customerMenu() {
        boolean on = true;
        while (on) {
            inp.printHeader("CUSTOMER PORTAL  [" + me.getUsername() + "]");
            System.out.println("  [1]  Browse Available Equipment");
            System.out.println("  [2]  Search Equipment");
            System.out.println("  [3]  Submit Rental Request");
            System.out.println("  [4]  Buy a Tool (one-time purchase)");
            System.out.println("  [5]  My Rentals");
            System.out.println("  [6]  Pay for a Rental (required before approval)");
            System.out.println("  [7]  Cancel a Rental (must be 2+ days before start)");
            System.out.println("  [8]  Request Extension (manager must approve)");
            System.out.println("  [9]  Confirm Job / Delivery Done");
            System.out.println("  [10] My Payment Records");
            System.out.println("  [11] Update My Profile");
            System.out.println("  [0]  Logout");
            switch (inp.readMenuChoice(11)) {
                case 1:
                    doViewAvailable();
                    break;
                case 2:
                    doSearchItems();
                    break;
                case 3:
                    doSubmitRental();
                    break;
                case 4:
                    doBuyTool();
                    break;
                case 5:
                    doMyRentals();
                    break;
                case 6:
                    doCustomerPay();
                    break;
                case 7:
                    doCancelRental();
                    break;
                case 8:
                    doRequestExtension();
                    break;
                case 9:
                    doCustomerConfirmDone();
                    break;
                case 10:
                    doMyPayments();
                    break;
                case 11:
                    doUpdateProfile();
                    break;
                case 0:
                    on = false;
                    me = null;
                    System.out.println("\n  Logged out.");
                    break;
            }
        }
    }

    // ══════════════════════════════════════════════════════════════
    // OPERATOR MENU
    // ══════════════════════════════════════════════════════════════
    private void operatorMenu() {
        Operator op = store.findOperatorByUserId(me.getUserId());
        if (op == null) {
            System.out.println("\n  [!] No operator profile. Contact manager.");
            inp.pause();
            me = null;
            return;
        }
        boolean on = true;
        while (on) {
            inp.printHeader("OPERATOR PANEL  [" + me.getUsername() + "]");
            System.out.printf("  Name: %s | Spec: %s | Status: %s | Available: %s | Updated: %s%n",
                    op.getName(), op.getSpecialization(), op.getWorkStatus(),
                    op.isAvailable() ? "YES" : "NO", op.getUpdatedAtStr());
            if (op.getAssignedRentalId() != -1)
                System.out.printf("  Current Job: RNT#%d as %s%n", op.getAssignedRentalId(), op.getAssignedRole());
            System.out.println();
            System.out.println("  [1] View My Assigned Jobs");
            System.out.println("  [2] Mark Job as DONE");
            System.out.println("  [3] Toggle Availability");
            System.out.println("  [0] Logout");
            switch (inp.readMenuChoice(3)) {
                case 1:
                    inp.printHeader("MY JOBS");
                    store.printRentalsByOperator(op.getOperatorId());
                    inp.pause();
                    break;
                case 2:
                    doOpMarkDone(op);
                    break;
                case 3:
                    doOpToggle(op);
                    break;
                case 0:
                    on = false;
                    me = null;
                    System.out.println("\n  Logged out.");
                    break;
            }
        }
    }

    private void doOpMarkDone(Operator op) {
        inp.printHeader("MARK JOB DONE");
        if (op.getAssignedRentalId() == -1) {
            System.out.println("  [!] No active job.");
            inp.pause();
            return;
        }
        if (!op.getWorkStatus().equals("ON_DUTY")) {
            System.out.printf("  [!] Status is '%s'.%n", op.getWorkStatus());
            inp.pause();
            return;
        }
        Rental r = store.findRentalById(op.getAssignedRentalId());
        EquipmentItem item = r != null ? store.findItemById(r.getItemId()) : null;
        System.out.printf("  Rental  : RNT#%d  |  Role: %s%n", op.getAssignedRentalId(), op.getAssignedRole());
        if (item != null && r != null)
            System.out.printf("  Equipment: %s x%d  |  Period: %s to %s%n",
                    item.getName(), r.getQuantity(), r.getStartDate(), r.getEndDate());
        if (inp.readYesNo("Confirm job is complete?")) {
            op.markJobDone();
            store.saveAll();
            System.out.println("  [OK] Status -> JOB_DONE. Awaiting manager confirmation.");
        }
        inp.pause();
    }

    private void doOpToggle(Operator op) {
        inp.printHeader("TOGGLE AVAILABILITY");
        System.out.printf("  Status: %s | Available: %s%n", op.getWorkStatus(), op.isAvailable() ? "YES" : "NO");
        if (op.getWorkStatus().equals("ON_DUTY") || op.getWorkStatus().equals("JOB_DONE")) {
            System.out.println("  [!] Cannot toggle while on active job.");
            inp.pause();
            return;
        }
        String target = op.isAvailable() ? "UNAVAILABLE (off-duty)" : "AVAILABLE (on-duty)";
        if (inp.readYesNo("Set yourself to " + target + "?")) {
            op.toggleAvailability();
            store.saveAll();
            System.out.println("  [OK] Updated: " + op.getWorkStatus());
        }
        inp.pause();
    }

    // ══════════════════════════════════════════════════════════════
    // DRIVER MENU
    // ══════════════════════════════════════════════════════════════
    private void driverMenu() {
        DeliveryAgent ag = store.findAgentByUserId(me.getUserId());
        if (ag == null) {
            System.out.println("\n  [!] No driver profile. Contact manager.");
            inp.pause();
            me = null;
            return;
        }
        boolean on = true;
        while (on) {
            inp.printHeader("DRIVER PANEL  [" + me.getUsername() + "]");
            System.out.printf("  Name: %s | Vehicle: %s | Status: %s | Available: %s | Updated: %s%n",
                    ag.getName(), ag.getVehicleType(), ag.getWorkStatus(),
                    ag.isAvailable() ? "YES" : "NO", ag.getUpdatedAtStr());
            if (ag.getAssignedRentalId() != -1)
                System.out.printf("  Current Delivery: RNT#%d%n", ag.getAssignedRentalId());
            System.out.println();
            System.out.println("  [1] View My Deliveries");
            System.out.println("  [2] Mark Delivery as DONE");
            System.out.println("  [3] Toggle Availability");
            System.out.println("  [0] Logout");
            switch (inp.readMenuChoice(3)) {
                case 1:
                    inp.printHeader("MY DELIVERIES");
                    store.printRentalsByAgent(ag.getAgentId());
                    inp.pause();
                    break;
                case 2:
                    doDrvMarkDone(ag);
                    break;
                case 3:
                    doDrvToggle(ag);
                    break;
                case 0:
                    on = false;
                    me = null;
                    System.out.println("\n  Logged out.");
                    break;
            }
        }
    }

    private void doDrvMarkDone(DeliveryAgent ag) {
        inp.printHeader("MARK DELIVERY DONE");
        if (ag.getAssignedRentalId() == -1) {
            System.out.println("  [!] No active delivery.");
            inp.pause();
            return;
        }
        if (!ag.getWorkStatus().equals("ON_DELIVERY")) {
            System.out.printf("  [!] Status is '%s'.%n", ag.getWorkStatus());
            inp.pause();
            return;
        }
        Rental r = store.findRentalById(ag.getAssignedRentalId());
        if (r != null) {
            EquipmentItem item = store.findItemById(r.getItemId());
            User cust = store.findUserById(r.getCustomerId());
            System.out.printf("  Rental   : RNT#%d%n", r.getRentalId());
            System.out.printf("  Equipment: %s x%d%n", item != null ? item.getName() : "?", r.getQuantity());
            System.out.printf("  Deliver to: %s%n", r.getDeliveryAddress());
            System.out.printf("  Customer : %s | %s%n", cust != null ? cust.getFullName() : "?",
                    cust != null ? cust.getContact() : "?");
        }
        if (inp.readYesNo("Confirm delivery is complete?")) {
            ag.markDelivered();
            store.saveAll();
            System.out.println("  [OK] Status -> DELIVERED. Awaiting manager confirmation.");
        }
        inp.pause();
    }

    private void doDrvToggle(DeliveryAgent ag) {
        inp.printHeader("TOGGLE AVAILABILITY");
        System.out.printf("  Status: %s | Available: %s%n", ag.getWorkStatus(), ag.isAvailable() ? "YES" : "NO");
        if (ag.getWorkStatus().equals("ON_DELIVERY") || ag.getWorkStatus().equals("DELIVERED")) {
            System.out.println("  [!] Cannot toggle during active delivery.");
            inp.pause();
            return;
        }
        String target = ag.isAvailable() ? "UNAVAILABLE" : "AVAILABLE";
        if (inp.readYesNo("Set yourself to " + target + "?")) {
            ag.toggleAvailability();
            store.saveAll();
            System.out.println("  [OK] Updated: " + ag.getWorkStatus());
        }
        inp.pause();
    }

    // ══════════════════════════════════════════════════════════════
    // SHARED — INVENTORY
    // ══════════════════════════════════════════════════════════════
    private void doAddEquipment() {
        inp.printHeader("ADD EQUIPMENT");
        String name = inp.readString("Equipment name: ");
        String cat = inp.readInt("Category [1]MACHINE [2]TOOL: ", 1, 2) == 1 ? "MACHINE" : "TOOL";
        if (cat.equals("MACHINE"))
            System.out.println("  Types: BULLDOZER/EXCAVATOR/BACKHOE/CRANE/MIXER/OTHER");
        else
            System.out.println("  Types: TILE_CUTTER/GRINDER/JACKHAMMER/COMPACTOR/DRILL/OTHER");
        String type = inp.readString("Type: ").toUpperCase();
        double rate = inp.readAmount("Daily rate");
        int qty = inp.readInt("Total units in stock: ", 1, 9999);
        boolean needOp = cat.equals("MACHINE") && inp.readYesNo("Requires operator?");
        boolean deliv = inp.readYesNo("Offer delivery?");
        double dFee = deliv ? inp.readAmount("Delivery fee (one-time)") : 0;
        String desc = inp.readString("Description: ");
        EquipmentItem item = new EquipmentItem(name, cat, type, rate, qty, needOp, deliv, dFee, desc);
        store.addItem(item);
        System.out.printf("  [OK] Item#%d added: %s (qty:%d)%n", item.getItemId(), item.getName(), qty);
        inp.pause();
    }

    private void doUpdateEquipment() {
        inp.printHeader("UPDATE EQUIPMENT");
        store.printAllItems();
        int id = inp.readInt("Item# to update (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        EquipmentItem item = store.findItemById(id);
        if (item == null) {
            System.out.println("  [!] Not found.");
            inp.pause();
            return;
        }
        System.out.println(
                "  [1]Name [2]Daily Rate [3]Delivery Fee [4]Description [5]Req.Operator [6]Deliverable [0]Cancel");
        switch (inp.readMenuChoice(6)) {
            case 1:
                item.setName(inp.readString("New name: "));
                break;
            case 2:
                item.setDailyRate(inp.readAmount("New daily rate"));
                break;
            case 3:
                item.setDeliveryFee(inp.readAmount("New delivery fee"));
                break;
            case 4:
                item.setDescription(inp.readString("New description: "));
                break;
            case 5:
                item.setRequiresOperator(inp.readYesNo("Requires operator?"));
                break;
            case 6:
                item.setDeliverable(inp.readYesNo("Offer delivery?"));
                break;
            case 0:
                return;
        }
        store.saveAll();
        System.out.println("  [OK] Item#" + id + " updated. Last updated: " + item.getUpdatedAtStr());
        inp.pause();
    }

    private void doAdjustStock() {
        inp.printHeader("ADJUST STOCK");
        store.printAllItems();
        int id = inp.readInt("Item# (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        EquipmentItem item = store.findItemById(id);
        if (item == null) {
            System.out.println("  [!] Not found.");
            inp.pause();
            return;
        }
        System.out.printf("  Current: %d avail / %d total%n", item.getAvailableQty(), item.getTotalQty());
        System.out.println("  [1] Add (restock)  [2] Remove (write-off)  [0] Cancel");
        int c = inp.readMenuChoice(2);
        if (c == 0)
            return;
        int qty = inp.readInt("Quantity: ", 1, 9999);
        if (c == 1) {
            item.addStock(qty);
            System.out.println("  [OK] Stock increased.");
        } else {
            item.removeStock(qty);
            System.out.println("  [OK] Stock reduced.");
        }
        store.saveAll();
        System.out.printf("  New: %d avail / %d total%n", item.getAvailableQty(), item.getTotalQty());
        inp.pause();
    }

    private void doDeactivateItem() {
        inp.printHeader("DEACTIVATE EQUIPMENT");
        store.printAllItems();
        int id = inp.readInt("Item# to deactivate (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        EquipmentItem item = store.findItemById(id);
        if (item == null) {
            System.out.println("  [!] Not found.");
            inp.pause();
            return;
        }
        if (inp.readYesNo("Deactivate " + item.getName() + "?")) {
            item.setActive(false);
            store.saveAll();
            System.out.println("  [OK] Deactivated. Item will no longer appear to customers.");
        }
        inp.pause();
    }

    private void doViewInventory() {
        inp.printHeader("FULL INVENTORY");
        store.printAllItems();
        inp.pause();
    }

    private void doSearchItems() {
        inp.printHeader("SEARCH EQUIPMENT");
        String kw = inp.readString("Enter keyword (name / type / category): ");
        store.searchItems(kw);
        inp.pause();
    }

    // ══════════════════════════════════════════════════════════════
    // SHARED — RENTALS
    // ══════════════════════════════════════════════════════════════
    private void doViewAllRentals() {
        inp.printHeader("VIEW RENTALS");
        System.out.println(
                "  [1]All  [2]Pending(unpaid)  [3]Awaiting Approval(paid)  [4]Approved  [5]Active  [6]Returned  [7]Rejected  [8]Cancelled");
        int c = inp.readMenuChoice(8);
        String filter = null;
        switch (c) {
            case 1:
                System.out.println();
                store.printAllRentals();
                break;
            case 2:
                filter = "PENDING";
                System.out.println();
                store.printRentalsByStatus(filter);
                break;
            case 3:
                filter = "AWAITING_APPROVAL";
                System.out.println();
                store.printRentalsByStatus(filter);
                break;
            case 4:
                filter = "APPROVED";
                System.out.println();
                store.printRentalsByStatus(filter);
                break;
            case 5:
                filter = "ACTIVE";
                System.out.println();
                store.printRentalsByStatus(filter);
                break;
            case 6:
                filter = "RETURNED";
                System.out.println();
                store.printRentalsByStatus(filter);
                break;
            case 7:
                filter = "REJECTED";
                System.out.println();
                store.printRentalsByStatus(filter);
                break;
            case 8:
                filter = "CANCELLED";
                System.out.println();
                store.printRentalsByStatus(filter);
                break;
            case 0:
                return;
        }
        if (c >= 1 && c <= 8 && inp.readYesNo("Download this list as PDF?")) {
            String f = PdfGenerator.rentalListPdf(store, filter);
            System.out.println("  [PDF] Saved: " + f);
        }
        inp.pause();
    }

    private void doApproveReject() {
        inp.printHeader("APPROVE / REJECT RENTAL");
        System.out.println("  AWAITING_APPROVAL = paid by customer, ready for your action.");
        System.out.println("  PENDING           = submitted but customer has NOT paid yet.");
        System.out.println();
        System.out.println("  --- AWAITING APPROVAL (paid - action required) ---");
        store.printRentalsByStatus("AWAITING_APPROVAL");
        System.out.println("  --- PENDING (not yet paid by customer) ---");
        store.printRentalsByStatus("PENDING");
        System.out.println();
        System.out.println("  You can only APPROVE or REJECT AWAITING_APPROVAL rentals.");
        System.out.println("  PENDING rentals need the customer to pay first.");
        int id = inp.readInt("RNT# to act on (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        Rental check = store.findRentalById(id);
        if (check != null && check.getStatus().equals("PENDING")) {
            System.out.println("  [!] RNT#" + id + " is PENDING — customer has not paid yet.");
            System.out.println("      Ask the customer to log in and pay before you can approve.");
            inp.pause();
            return;
        }
        System.out.println("  [1] APPROVE   [2] REJECT   [0] Cancel");
        int c = inp.readMenuChoice(2);
        if (c == 0)
            return;
        String note = inp.readString(c == 1 ? "Approval note (or press space): " : "Rejection reason: ");
        try {
            if (c == 1)
                svc.approveRental(id, note);
            else
                svc.rejectRental(id, note);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doActivateRental() {
        inp.printHeader("MARK ACTIVE");
        store.printRentalsByStatus("APPROVED");
        int id = inp.readInt("RNT# to activate (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        try {
            svc.activateRental(id);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doReturnRental() {
        inp.printHeader("CONFIRM EQUIPMENT RETURNED");
        System.out.println("  This confirms the equipment is physically back at the shop.");
        System.out.println("  Effect: Stock restored, operator/driver freed, rental closed.");
        System.out.println("  NOTE: This is NOT cancellation. This closes a completed rental.");
        System.out.println();
        store.printRentalsByStatus("ACTIVE");
        int id = inp.readInt("RNT# to confirm returned (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        try {
            svc.returnRental(id);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doRecordPayment() {
        inp.printHeader("RECORD PAYMENT");
        int id = inp.readInt("RNT# (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        Payment pay = store.findPaymentByRentalId(id);
        if (pay == null) {
            System.out.println("  [!] No payment record.");
            inp.pause();
            return;
        }
        pay.printReceipt();
        if (pay.getStatus().equals("PAID")) {
            System.out.println("  [!] Already paid.");
            inp.pause();
            return;
        }
        String method = inp.readPaymentMethod();
        String ref = method.equals("CASH")
                ? "CASH-RNT" + id + "-" + (System.currentTimeMillis() % 100000)
                : inp.readString("Reference number: ");
        String date = inp.readDate("Payment date");
        try {
            svc.processPayment(id, method, ref, date);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doOverdue() {
        inp.printHeader("OVERDUE RENTALS");
        svc.printOverdueRentals();
        inp.pause();
    }

    private void doAuditLog() {
        inp.printHeader("RENTAL AUDIT LOG");
        int id = inp.readInt("RNT# to view audit log (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        Rental r = store.findRentalById(id);
        if (r == null) {
            System.out.println("  [!] Not found.");
            inp.pause();
            return;
        }
        System.out.printf("%n  Audit Log for RNT#%d:%n", id);
        r.getAuditLog().forEach(entry -> System.out.println("  " + entry));
        inp.pause();
    }

    // ══════════════════════════════════════════════════════════════
    // SHARED — STAFF MANAGEMENT
    // ══════════════════════════════════════════════════════════════
    private void doAddStaff(String role) {
        inp.printHeader("ADD " + role);
        User u = buildStaffUser(role);
        if (u == null)
            return;
        store.addUser(u);
        System.out.printf("  [OK] %s created. UID#%d  Login: %s%n", role, u.getUserId(), u.getUsername());
        inp.pause();
    }

    private void doAddOperator() {
        inp.printHeader("ADD OPERATOR");
        System.out
                .println("  NOTE: Operator operates machines. Delivery vehicle details are for Delivery Agents only.");
        System.out.println("  Step 1 of 2 — Login account");
        User u = buildStaffUser("OPERATOR");
        if (u == null)
            return;
        store.addUser(u);
        System.out.println("\n  Step 2 of 2 — Work details");
        System.out.println("  Specializations: BULLDOZER/EXCAVATOR/BACKHOE/CRANE/GENERAL");
        String spec = inp.readString("Machine specialization: ").toUpperCase();
        double rate = inp.readAmount("Daily rate");
        Operator op = new Operator(u.getFullName(), spec, rate, u.getUserId());
        store.addOperator(op);
        System.out.printf("  [OK] Operator OP#%d created. Login: %s%n", op.getOperatorId(), u.getUsername());
        inp.pause();
    }

    private void doAddAgent() {
        inp.printHeader("ADD DELIVERY AGENT");
        System.out.println("  Step 1 of 2 — Login account");
        User u = buildStaffUser("DRIVER");
        if (u == null)
            return;
        store.addUser(u);
        System.out.println("\n  Step 2 of 2 — Work details");
        System.out.println("  Vehicle types: FLATBED/TRUCK/VAN/PICKUP");
        String vehicle = inp.readString("Vehicle type: ").toUpperCase();
        String license = inp.readString("License/Plate number: ").toUpperCase();
        double rate = inp.readAmount("Daily rate");
        DeliveryAgent ag = new DeliveryAgent(u.getFullName(), vehicle, license, rate, u.getUserId());
        store.addAgent(ag);
        System.out.printf("  [OK] Driver DRV#%d created. Login: %s%n", ag.getAgentId(), u.getUsername());
        inp.pause();
    }

    private User buildStaffUser(String role) {
        String username;
        while (true) {
            username = inp.readString("Username (4-20 alphanum/_): ");
            if (!inp.isValidUsername(username)) {
                System.out.println("  [!] 4-20 alphanum/_ only.");
                continue;
            }
            if (store.findUserByUsername(username) != null) {
                System.out.println("  [!] Username taken.");
                continue;
            }
            break;
        }
        String password;
        while (true) {
            password = inp.readPassword("Password (min 6 chars): ");
            if (!inp.isValidPassword(password))
                System.out.println("  [!] Min 6 chars.");
            else
                break;
        }
        String fullName = inp.readString("Full name: ");
        String email;
        while (true) {
            email = inp.readString("Email: ");
            if (!inp.isValidEmail(email)) {
                System.out.println("  [!] Invalid email.");
                continue;
            }
            if (store.findUserByEmail(email) != null) {
                System.out.println("  [!] Email already registered.");
                continue;
            }
            break;
        }
        String contact;
        while (true) {
            contact = inp.readString("Mobile (09XXXXXXXXX): ");
            if (!inp.isValidContact(contact))
                System.out.println("  [!] 11 digits, starts with 09.");
            else
                break;
        }
        String address = inp.readString("Address: ");
        return new User(username, password, role, fullName, email, contact, address);
    }

    private void doViewUsers() {
        inp.printHeader("ALL USERS");
        System.out.println("  [1]All [2]Owner [3]Manager [4]Customer [5]Operator [6]Driver");
        switch (inp.readMenuChoice(6)) {
            case 1:
                System.out.println();
                store.printAllUsers(null);
                break;
            case 2:
                System.out.println();
                store.printAllUsers("OWNER");
                break;
            case 3:
                System.out.println();
                store.printAllUsers("MANAGER");
                break;
            case 4:
                System.out.println();
                store.printAllUsers("CUSTOMER");
                break;
            case 5:
                System.out.println();
                store.printAllUsers("OPERATOR");
                break;
            case 6:
                System.out.println();
                store.printAllUsers("DRIVER");
                break;
            case 0:
                return;
        }
        inp.pause();
    }

    private void doDeactivateUser() {
        inp.printHeader("DEACTIVATE USER");
        store.printAllUsers(null);
        int id = inp.readInt("UID# (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        User u = store.findUserById(id);
        if (u == null) {
            System.out.println("  [!] Not found.");
            inp.pause();
            return;
        }
        if (u.getRole().equals("OWNER")) {
            System.out.println("  [!] Cannot modify owner.");
            inp.pause();
            return;
        }
        if (u.getUserId() == me.getUserId()) {
            System.out.println("  [!] Cannot modify yourself.");
            inp.pause();
            return;
        }
        if (inp.readYesNo("Deactivate " + u.getFullName() + "?")) {
            u.setActive(false);
            store.saveAll();
            System.out.println("  [OK] Deactivated.");
        }
        inp.pause();
    }

    private void doViewOperators() {
        inp.printHeader("ALL OPERATORS");
        store.printAllOperators();
        if (inp.readYesNo("Download as PDF?")) {
            String f = PdfGenerator.operatorReportPdf(store);
            System.out.println("  [PDF] Saved: " + f);
        }
        inp.pause();
    }

    private void doViewAgents() {
        inp.printHeader("ALL DELIVERY AGENTS");
        store.printAllAgents();
        if (inp.readYesNo("Download as PDF?")) {
            String f = PdfGenerator.agentReportPdf(store);
            System.out.println("  [PDF] Saved: " + f);
        }
        inp.pause();
    }

    private void doSearchCustomers() {
        inp.printHeader("SEARCH CUSTOMERS");
        String kw = inp.readString("Name / email / contact: ");
        store.searchCustomers(kw);
        inp.pause();
    }

    // ══════════════════════════════════════════════════════════════
    // REPORTS
    // ══════════════════════════════════════════════════════════════
    // ── CUSTOMER: CONFIRM JOB/DELIVERY DONE (Step 2 of 3) ──────────
    private void doCustomerConfirmDone() {
        inp.printHeader("CONFIRM JOB / DELIVERY DONE");
        System.out.println("  Confirm only after:");
        System.out.println("  - Operator has marked job DONE  (you can see status below)");
        System.out.println("  - Driver has marked delivery DONE");
        System.out.println("  After you confirm, the manager will finalise the return.");
        System.out.println();
        store.printRentalsByCustomer(me.getUserId());
        int id = inp.readInt("RNT# to confirm (0=back): ", 0, 9999);
        if (id == 0)
            return;
        try {
            svc.customerConfirmDone(id, me.getUserId());
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    // ── MANAGER/OWNER: APPROVE OR REJECT EXTENSION REQUEST ─────────
    private void doExtensionApproval() {
        inp.printHeader("APPROVE / REJECT EXTENSION REQUEST");
        System.out.println("  Active rentals with PENDING extension requests:");
        System.out.println();
        boolean found = false;
        for (Rental r : store.getRentals()) {
            if (r.isExtensionRequested() && r.getExtensionStatus().equals("PENDING")) {
                User cust = store.findUserById(r.getCustomerId());
                EquipmentItem item = store.findItemById(r.getItemId());
                System.out.printf("  RNT#%-4d | %-20s | Customer: %-18s | Current end: %s | Requested: %s%n",
                        r.getRentalId(),
                        item != null ? item.getName() : "?",
                        cust != null ? cust.getFullName() : "?",
                        r.getEndDate(),
                        r.getRequestedEndDate());
                found = true;
            }
        }
        if (!found) {
            System.out.println("  (No pending extension requests)");
            inp.pause();
            return;
        }
        int id = inp.readInt("RNT# to act on (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        Rental r = store.findRentalById(id);
        if (r == null || !r.isExtensionRequested()) {
            System.out.println("  [!] No pending extension for that RNT#.");
            inp.pause();
            return;
        }
        System.out.printf("  Requested new end date: %s  (current: %s)%n",
                r.getRequestedEndDate(), r.getEndDate());
        System.out.println("  [1] APPROVE extension   [2] REJECT extension   [0] Cancel");
        int c = inp.readMenuChoice(2);
        if (c == 0)
            return;
        String note = inp.readString(c == 1 ? "Approval note (or press space): " : "Rejection reason: ");
        try {
            if (c == 1)
                svc.approveExtension(id, note);
            else
                svc.rejectExtension(id, note);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doSummary() {
        inp.printHeader("SYSTEM SUMMARY");
        System.out.printf("  %-36s : %d%n", "Available equipment types", store.countAvailableItems());
        System.out.printf("  %-36s : %d%n", "Pending (unpaid) requests", store.countRentalsByStatus("PENDING"));
        System.out.printf("  %-36s : %d%n", "Awaiting Approval (paid)",
                store.countRentalsByStatus("AWAITING_APPROVAL"));
        System.out.printf("  %-36s : %d%n", "Approved rentals", store.countRentalsByStatus("APPROVED"));
        System.out.printf("  %-36s : %d%n", "Active rentals", store.countRentalsByStatus("ACTIVE"));
        System.out.printf("  %-36s : %d%n", "Returned (completed)", store.countRentalsByStatus("RETURNED"));
        System.out.printf("  %-36s : %d%n", "Rejected", store.countRentalsByStatus("REJECTED"));
        System.out.printf("  %-36s : %d%n", "Cancelled by customer", store.countRentalsByStatus("CANCELLED"));
        System.out.println();
        System.out.println("  Overdue Check:");
        svc.printOverdueRentals();
        System.out.println();
        if (inp.readYesNo("Download summary as PDF?")) {
            String f = PdfGenerator.summaryPdf(store, svc);
            System.out.println("  [PDF] Saved: " + f);
        }
        inp.pause();
    }

    private void doPaymentReport() {
        inp.printHeader("PAYMENT REPORT");
        store.printAllPayments();
        if (inp.readYesNo("Download as PDF?")) {
            String f = PdfGenerator.paymentReportPdf(store);
            System.out.println("  [PDF] Saved: " + f);
        }
        inp.pause();
    }

    private void doMonthlyRevenue() {
        inp.printHeader("MONTHLY REVENUE");
        store.printMonthlyRevenue();
        if (inp.readYesNo("Download as PDF?")) {
            String f = PdfGenerator.monthlyRevenuePdf(store);
            System.out.println("  [PDF] Saved: " + f);
        }
        inp.pause();
    }

    private void doItemUsage() {
        inp.printHeader("ITEM USAGE");
        store.printItemUsageReport();
        if (inp.readYesNo("Download as PDF?")) {
            String f = PdfGenerator.itemUsagePdf(store);
            System.out.println("  [PDF] Saved: " + f);
        }
        inp.pause();
    }

    private void doBackups() {
        inp.printHeader("DATA BACKUPS");
        FileManager.listBackups();
        inp.pause();
    }

    // ══════════════════════════════════════════════════════════════
    // CUSTOMER ACTIONS
    // ══════════════════════════════════════════════════════════════
    private void doViewAvailable() {
        inp.printHeader("AVAILABLE EQUIPMENT");
        store.printAvailableItems();
        inp.pause();
    }

    private void doSubmitRental() {
        inp.printHeader("SUBMIT RENTAL REQUEST");
        store.printAvailableItems();
        int itemId = inp.readInt("Item# to rent (0=cancel): ", 0, 9999);
        if (itemId == 0)
            return;
        EquipmentItem item = store.findItemById(itemId);
        if (item == null || !item.isActive()) {
            System.out.println("  [!] Item not found.");
            inp.pause();
            return;
        }
        if (!item.isAvailable()) {
            System.out.println("  [!] No units available.");
            inp.pause();
            return;
        }

        System.out.printf("%n  Selected : %s  |  PHP %.2f/day  |  Available: %d unit(s)%n",
                item.getName(), item.getDailyRate(), item.getAvailableQty());
        System.out.printf("  Desc     : %s%n", item.getDescription());

        int qty = inp.readInt("Quantity (1-" + item.getAvailableQty() + "): ", 1, item.getAvailableQty());
        String startDate = inp.readDate("Start date");
        String endDate = inp.readDate("End date  ");

        int days;
        try {
            days = (int) java.time.temporal.ChronoUnit.DAYS.between(
                    java.time.LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    java.time.LocalDate.parse(endDate, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            if (days < 1) {
                System.out.println("  [!] End date must be after start date.");
                inp.pause();
                return;
            }
        } catch (Exception e) {
            System.out.println("  [!] Date error.");
            inp.pause();
            return;
        }

        boolean needsDel = false;
        String delAddr = "";
        if (item.isDeliverable()) {
            System.out.printf("  Delivery fee: PHP %.2f (one-time)%n", item.getDeliveryFee());
            needsDel = inp.readYesNo("Request delivery?");
            if (needsDel)
                delAddr = inp.readString("Delivery address: ");
        }
        boolean needsOp = false;
        if (item.requiresOperator() && item.isMachine()) {
            Operator avail = store.findAvailableOperator(item.getType());
            if (avail != null) {
                System.out.printf("  Operator: %s @ PHP %.2f/day%n", avail.getName(), avail.getDailyRate());
                needsOp = inp.readYesNo("Assign operator?");
            } else {
                System.out.println("  [NOTE] No operator available. You may continue without one.");
                if (!inp.readYesNo("Continue without operator?")) {
                    inp.pause();
                    return;
                }
            }
        }

        double[] cost = svc.calculateCost(item, qty, days, needsOp, needsDel);
        System.out.println("\n  ============== COST ESTIMATE ==============");
        System.out.printf("  %-30s : PHP %,12.2f%n", "Base (" + item.getDailyRate() + "x" + qty + "x" + days + "d)",
                cost[0]);
        if (cost[1] > 0)
            System.out.printf("  %-30s : PHP %,12.2f%n", "Operator fee", cost[1]);
        if (cost[2] > 0)
            System.out.printf("  %-30s : PHP %,12.2f%n", "Delivery fee", cost[2]);
        System.out.println("  ------------------------------------------");
        System.out.printf("  %-30s : PHP %,12.2f%n", "TOTAL ESTIMATE", cost[3]);
        System.out.println("  ==========================================");

        if (!inp.readYesNo("Submit rental request?")) {
            System.out.println("  Cancelled.");
            inp.pause();
            return;
        }
        try {
            Rental r = svc.createRental(me.getUserId(), itemId, qty,
                    startDate, endDate, needsOp, needsDel, delAddr);
            System.out.printf("  [OK] Submitted! RNT#%d  Status: PENDING  Est. Total: PHP %,.2f%n",
                    r.getRentalId(), cost[3]);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doMyRentals() {
        inp.printHeader("MY RENTALS");
        store.printRentalsByCustomer(me.getUserId());
        inp.pause();
    }

    private void doCancelRental() {
        inp.printHeader("CANCEL RENTAL");
        System.out.println("  Note: You can only cancel if the start date is at least 2 days away.");
        System.out.println("  Cancellable rentals (PENDING or AWAITING_APPROVAL):");
        System.out.println();
        store.printRentalsByCustomerAndStatuses(me.getUserId(), "PENDING", "AWAITING_APPROVAL");
        int id = inp.readInt("RNT# to cancel (0=back): ", 0, 9999);
        if (id == 0)
            return;
        try {
            svc.cancelRental(id, me.getUserId());
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doRequestExtension() {
        inp.printHeader("REQUEST EXTENSION");
        System.out.println("  Note: Extension requests require manager/owner approval.");
        System.out.println();
        store.printRentalsByCustomer(me.getUserId());
        int id = inp.readInt("RNT# to request extension for (0=back): ", 0, 9999);
        if (id == 0)
            return;
        Rental r = store.findRentalById(id);
        if (r == null || r.getCustomerId() != me.getUserId()) {
            System.out.println("  [!] Rental not found or not yours.");
            inp.pause();
            return;
        }
        if (!r.isActive()) {
            System.out.println("  [!] Only ACTIVE rentals can be extended.");
            inp.pause();
            return;
        }
        if (r.isExtensionRequested()) {
            System.out.printf("  [!] You already have a pending extension request to %s.%n",
                    r.getRequestedEndDate());
            inp.pause();
            return;
        }
        System.out.printf("  Current end date : %s%n", r.getEndDate());
        String newEnd = inp.readDate("Requested new end date");
        try {
            svc.requestExtension(id, me.getUserId(), newEnd);
        } catch (Exception e) {
            System.out.println("  [!] " + e.getMessage());
        }
        inp.pause();
    }

    private void doMyPayments() {
        inp.printHeader("MY PAYMENTS");
        store.printPaymentsByCustomer(me.getUserId());
        int id = inp.readInt("RNT# for full receipt (0=back): ", 0, 9999);
        if (id == 0)
            return;
        Rental r = store.findRentalById(id);
        if (r == null || r.getCustomerId() != me.getUserId()) {
            System.out.println("  [!] Not yours.");
            inp.pause();
            return;
        }
        Payment pay = store.findPaymentByRentalId(id);
        if (pay == null) {
            System.out.println("  No record.");
            inp.pause();
            return;
        }
        pay.printReceipt();
        if (inp.readYesNo("Download receipt as PDF?")) {
            EquipmentItem item = store.findItemById(r.getItemId());
            User cust = store.findUserById(r.getCustomerId());
            String f = PdfGenerator.receiptPdf(pay, r, item, cust);
            System.out.println("  [PDF] Receipt saved: " + f);
        }
        inp.pause();
    }

    private void doCustomerPay() {
        inp.printHeader("PAY FOR A RENTAL");
        System.out.println("  Note: Only GCASH and BANK_TRANSFER accepted. Cash is not allowed.");
        System.out.println("  Paying confirms your rental request and sends it for manager approval.");
        System.out.println("  Payment date must be BEFORE the rental start date.");
        System.out.println();
        System.out.println("  Your PENDING (unpaid) rentals:");
        boolean any = false;
        for (Rental r : store.getRentals()) {
            if (r.getCustomerId() != me.getUserId())
                continue;
            if (!r.getStatus().equals("PENDING"))
                continue;
            Payment p = store.findPaymentByRentalId(r.getRentalId());
            if (p == null || p.getStatus().equals("PAID"))
                continue;
            EquipmentItem item = store.findItemById(r.getItemId());
            System.out.printf("  RNT#%-4d | %-22s x%d | Start: %s | End: %s | Due: PHP %,.2f%n",
                    r.getRentalId(),
                    item != null ? item.getName() : "?", r.getQuantity(),
                    r.getStartDate(), r.getEndDate(), p.getTotalAmount());
            any = true;
        }
        if (!any) {
            System.out.println("  (No unpaid rentals found)");
            inp.pause();
            return;
        }

        int id = inp.readInt("RNT# to pay (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        Rental r = store.findRentalById(id);
        if (r == null || r.getCustomerId() != me.getUserId()) {
            System.out.println("  [!] Rental not found or not yours.");
            inp.pause();
            return;
        }
        if (!r.getStatus().equals("PENDING")) {
            System.out.println("  [!] This rental is not in PENDING status. Status: " + r.getStatus());
            inp.pause();
            return;
        }

        Payment pay = store.findPaymentByRentalId(id);
        if (pay == null || pay.getStatus().equals("PAID")) {
            System.out.println("  [!] Already paid or no payment record.");
            inp.pause();
            return;
        }

        EquipmentItem item = store.findItemById(r.getItemId());
        System.out.println("\n  =========== PAYMENT SUMMARY ===========");
        System.out.printf("  Rental      : RNT#%d%n", r.getRentalId());
        System.out.printf("  Equipment   : %s x%d%n", item != null ? item.getName() : "?", r.getQuantity());
        System.out.printf("  Period      : %s  to  %s  (%d days)%n",
                r.getStartDate(), r.getEndDate(), r.getDays());
        System.out.println("  ---------------------------------------");
        System.out.printf("  Base Rental : PHP %,.2f%n", pay.getBaseAmount());
        if (pay.getOperatorFee() > 0)
            System.out.printf("  Operator Fee: PHP %,.2f%n", pay.getOperatorFee());
        if (pay.getDeliveryFee() > 0)
            System.out.printf("  Delivery Fee: PHP %,.2f%n", pay.getDeliveryFee());
        System.out.println("  ---------------------------------------");
        System.out.printf("  TOTAL DUE   : PHP %,.2f%n", pay.getTotalAmount());
        System.out.println("  =======================================");
        System.out.println("  [!] Cash is NOT accepted.");

        if (!inp.readYesNo("Proceed to payment?")) {
            System.out.println("  Payment cancelled. Your rental is still PENDING.");
            inp.pause();
            return;
        }

        // Choose payment method
        String method = inp.readPaymentMethod();
        String ref;
        if (method.equals("GCASH")) {
            System.out.printf("  Send PHP %,.2f to BuildRight GCash: 09XX-XXX-XXXX%n",
                    pay.getTotalAmount());
            ref = inp.readString("Enter GCash Reference Number from receipt: ");
        } else {
            System.out.println("  Bank : BDO / BPI  |  BuildRight Construction Corp.");
            System.out.println("  Acc# : 1234-5678-9012");
            System.out.printf("  Amount: PHP %,.2f%n", pay.getTotalAmount());
            ref = inp.readString("Enter Bank Transfer Reference Number: ");
        }

        // Payment date — loop until a valid date (before start date) is entered
        String date = null;
        while (true) {
            System.out.printf("  [!] Payment date must be BEFORE the rental start date (%s).%n",
                    r.getStartDate());
            date = inp.readDate("Payment date");
            try {
                // Validate in RentalApp before calling service
                java.time.LocalDate payDate = java.time.LocalDate.parse(date,
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                java.time.LocalDate startDate = java.time.LocalDate.parse(r.getStartDate(),
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                if (!payDate.isBefore(startDate)) {
                    System.out.printf(
                            "  [!] Invalid payment date. '%s' is NOT before the rental start date '%s'.%n" +
                                    "      Please enter a date earlier than %s.%n",
                            date, r.getStartDate(), r.getStartDate());
                    // Rental stays PENDING — customer can try again
                    continue;
                }
                break; // valid date entered
            } catch (Exception e) {
                System.out.println("  [!] Date error. Use DD/MM/YYYY format.");
            }
        }

        // Now process payment
        try {
            svc.processPayment(id, method, ref, date);
            System.out.println("\n  +------------------------------------------+");
            System.out.println("  |         PAYMENT SUCCESSFUL!              |");
            System.out.printf("  |  RNT#%-4d  |  %-20s      |%n", id, method);
            System.out.printf("  |  Amount : PHP %,.2f%n", pay.getTotalAmount());
            System.out.println("  |  Status : AWAITING MANAGER APPROVAL      |");
            System.out.println("  |  Manager will review and approve shortly. |");
            System.out.println("  |  Thank you for choosing BuildRight!       |");
            System.out.println("  +------------------------------------------+");
            // Offer PDF receipt immediately
            if (inp.readYesNo("Download payment receipt as PDF?")) {
                EquipmentItem itm = store.findItemById(r.getItemId());
                String f = PdfGenerator.receiptPdf(pay, r, itm, me);
                System.out.println("  [PDF] Receipt saved: " + f);
            }
        } catch (Exception e) {
            System.out.println("  [!] Payment failed: " + e.getMessage());
            System.out.println("  Your rental is still PENDING. Please try again.");
        }
        inp.pause();
    }

    // ── OWNER/MANAGER: SET TOOL FOR SALE ───────────────────────────
    private void doSetToolForSale() {
        inp.printHeader("SET TOOL FOR SALE");
        System.out.println("  Only TOOL category items can be sold. MACHINES are rent-only.");
        System.out.println();
        // Show only tools
        store.getItems().stream()
                .filter(i -> !i.isMachine() && i.isActive())
                .forEach(i -> System.out.println("  " + i));
        System.out.println();
        int id = inp.readInt("Item# to configure (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        EquipmentItem item = store.findItemById(id);
        if (item == null) {
            System.out.println("  [!] Item not found.");
            inp.pause();
            return;
        }
        if (item.isMachine()) {
            System.out.println("  [!] Machines cannot be sold — rent only.");
            inp.pause();
            return;
        }
        if (!item.isActive()) {
            System.out.println("  [!] Item is inactive.");
            inp.pause();
            return;
        }

        System.out.printf("  Current : %s | For Sale: %s | Sale Price: PHP %.2f%n",
                item.getName(), item.isForSale() ? "YES" : "NO", item.getSalePrice());
        boolean forSale = inp.readYesNo("Mark this tool as available for sale?");
        double price = 0;
        if (forSale) {
            price = inp.readAmount("Sale price per unit");
        }
        item.setForSale(forSale);
        item.setSalePrice(price);
        store.saveAll();
        System.out.printf("  [OK] %s is now %s.%n", item.getName(), forSale ? "FOR SALE @ PHP " + price : "RENT ONLY");
        inp.pause();
    }

    // ── CUSTOMER: BUY A TOOL ────────────────────────────────────────
    private void doBuyTool() {
        inp.printHeader("BUY A TOOL");
        System.out.println("  Note: Only TOOL items marked for sale can be purchased.");
        System.out.println("  Payment: GCASH or BANK_TRANSFER only. No cash.");
        System.out.println();
        boolean any = false;
        for (EquipmentItem i : store.getItems()) {
            if (i.isForSale() && i.isAvailable()) {
                System.out.printf("  Item#%-3d | %-22s | %-13s | Qty: %d | Sale: PHP %,.2f%s%n",
                        i.getItemId(), i.getName(), i.getType(), i.getAvailableQty(),
                        i.getSalePrice(),
                        i.isDeliverable() ? " | DELIVERY AVAILABLE PHP" + String.format("%,.0f", i.getDeliveryFee())
                                : "");
                any = true;
            }
        }
        if (!any) {
            System.out.println("  (No tools available for sale)");
            inp.pause();
            return;
        }
        System.out.println();

        int id = inp.readInt("Item# to buy (0=cancel): ", 0, 9999);
        if (id == 0)
            return;
        EquipmentItem item = store.findItemById(id);
        if (item == null || !item.isActive()) {
            System.out.println("  [!] Item not found.");
            inp.pause();
            return;
        }
        if (!item.isForSale()) {
            System.out.println("  [!] Not available for sale.");
            inp.pause();
            return;
        }
        if (!item.isAvailable()) {
            System.out.println("  [!] No stock.");
            inp.pause();
            return;
        }

        int qty = inp.readInt("Quantity to buy (1-" + item.getAvailableQty() + "): ", 1, item.getAvailableQty());

        // Delivery option (only if item offers it)
        boolean needsDel = false;
        String delAddr = "";
        double delFee = 0;
        if (item.isDeliverable()) {
            System.out.printf("  Delivery available: PHP %,.2f (one-time)%n", item.getDeliveryFee());
            needsDel = inp.readYesNo("Request delivery to your address?");
            if (needsDel) {
                delAddr = inp.readString("Delivery address: ");
                delFee = item.getDeliveryFee();
            }
        }

        double itemTotal = item.getSalePrice() * qty;
        double total = itemTotal + delFee;

        System.out.println("\n  =========== PURCHASE SUMMARY ===========");
        System.out.printf("  Item       : %s%n", item.getName());
        System.out.printf("  Type       : %s%n", item.getType());
        System.out.printf("  Qty        : %d unit(s)%n", qty);
        System.out.printf("  Unit Price : PHP %,.2f%n", item.getSalePrice());
        System.out.printf("  Items Total: PHP %,.2f%n", itemTotal);
        if (needsDel) {
            System.out.printf("  Delivery   : PHP %,.2f  → %s%n", delFee, delAddr);
        }
        System.out.println("  ----------------------------------------");
        System.out.printf("  TOTAL      : PHP %,.2f%n", total);
        System.out.println("  =========================================");
        System.out.println("  [!] Cash is NOT accepted.");

        if (!inp.readYesNo("Proceed to purchase?")) {
            System.out.println("  Cancelled.");
            inp.pause();
            return;
        }

        // Payment method
        String method = inp.readPaymentMethod();
        String ref;
        if (method.equals("GCASH")) {
            System.out.printf("  Send PHP %,.2f to BuildRight GCash: 09XX-XXX-XXXX%n", total);
            ref = inp.readString("Enter GCash Reference Number: ");
        } else {
            System.out.println("  Bank: BDO / BPI | BuildRight Construction Corp. | Acc# 1234-5678-9012");
            System.out.printf("  Amount: PHP %,.2f%n", total);
            ref = inp.readString("Enter Bank Transfer Reference Number: ");
        }

        // Purchase date
        String purchaseDate = inp.readDate("Purchase date");

        // Deduct stock and save
        item.removeStock(qty);
        store.saveAll();

        System.out.println("\n  +------------------------------------------+");
        System.out.println("  |          PURCHASE SUCCESSFUL!            |");
        System.out.printf("  |  %-22s x%d unit(s)      |%n", item.getName(), qty);
        System.out.printf("  |  Total Paid : PHP %,.2f%n", total);
        System.out.printf("  |  Method     : %s%n", method);
        System.out.printf("  |  Reference  : %s%n", ref);
        if (needsDel)
            System.out.printf("  |  Delivery to: %s%n", delAddr);
        System.out.println("  |  Thank you for your purchase!            |");
        System.out.println("  +------------------------------------------+");

        // Generate PDF receipt automatically
        String pdfPath = PdfGenerator.salePdf(item, me, qty, total,
                method, ref, purchaseDate, needsDel, delAddr, delFee);
        System.out.println("  [PDF] Sale receipt saved: " + pdfPath);
        inp.pause();
    }

    private void doUpdateProfile() {
        inp.printHeader("UPDATE MY PROFILE");
        System.out.printf("  Current: %s | %s | %s%n", me.getFullName(), me.getContact(), me.getAddress());
        System.out.println("  [1] Update Contact  [2] Update Address  [3] Change Password  [0] Cancel");
        switch (inp.readMenuChoice(3)) {
            case 1:
                String contact;
                while (true) {
                    contact = inp.readString("New mobile (09XXXXXXXXX): ");
                    if (inp.isValidContact(contact))
                        break;
                    System.out.println("  [!] 11 digits starting with 09.");
                }
                me.setContact(contact);
                store.saveAll();
                System.out.println("  [OK] Contact updated. " + me.getUpdatedAtStr());
                break;
            case 2:
                me.setAddress(inp.readString("New address: "));
                store.saveAll();
                System.out.println("  [OK] Address updated. " + me.getUpdatedAtStr());
                break;
            case 3:
                String oldPw = inp.readPassword("Current password: ");
                if (!me.getPassword().equals(oldPw)) {
                    System.out.println("  [!] Wrong password.");
                    break;
                }
                String newPw;
                while (true) {
                    newPw = inp.readPassword("New password (min 6): ");
                    if (inp.isValidPassword(newPw))
                        break;
                    System.out.println("  [!] Min 6 chars.");
                }
                me.setPassword(newPw);
                store.saveAll();
                System.out.println("  [OK] Password changed. " + me.getUpdatedAtStr());
                break;
            case 0:
                return;
        }
        inp.pause();
    }
}