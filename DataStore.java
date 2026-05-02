import java.util.*;
import java.util.stream.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================================================================
// DataStore - all data stored in ArrayList collections
// Provides find, filter, and print operations
// Auto-saves after every mutation
// ================================================================
public class DataStore {
    private List<User> users = new ArrayList<>();
    private List<EquipmentItem> items = new ArrayList<>();
    private List<Rental> rentals = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();
    private List<Operator> operators = new ArrayList<>();
    private List<DeliveryAgent> agents = new ArrayList<>();

    // Expose lists for FileManager
    public List<User> getUsers() {
        return users;
    }

    public List<EquipmentItem> getItems() {
        return items;
    }

    public List<Rental> getRentals() {
        return rentals;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public List<Operator> getOperators() {
        return operators;
    }

    public List<DeliveryAgent> getAgents() {
        return agents;
    }

    public DataStore() {
        FileManager.init();
        boolean loaded = FileManager.loadAll(users, items, rentals, payments, operators, agents);
        if (!loaded)
            seedData();
    }

    // ==================== SEED DATA ====================
    private void seedData() {
        // Users
        users.add(new User("admin", "admin123", "OWNER", "System Owner", "owner@buildright.ph", "09001234567",
                "Head Office"));
        users.add(new User("manager1", "mgr123", "MANAGER", "Juan Dela Cruz", "juan@buildright.ph", "09107654321",
                "Branch 1"));
        users.add(new User("cust1", "cust123", "CUSTOMER", "Maria Santos", "maria@gmail.com", "09221234567",
                "123 Rizal St"));
        users.add(new User("cust2", "cust456", "CUSTOMER", "Pedro Reyes", "pedro@gmail.com", "09331234567",
                "456 Mabini Ave"));
        users.add(new User("op1", "op1pass", "OPERATOR", "Carlos Mendoza", "carlos@buildright.ph", "09441234567",
                "Staff Barracks"));
        users.add(new User("op2", "op2pass", "OPERATOR", "Ramon Villanueva", "ramon@buildright.ph", "09551234567",
                "Staff Barracks"));
        users.add(new User("op3", "op3pass", "OPERATOR", "Eddie Castillo", "eddie@buildright.ph", "09661234567",
                "Staff Barracks"));
        users.add(new User("drv1", "drv1pass", "DRIVER", "Manny Pacquiao", "manny@buildright.ph", "09771234567",
                "Driver Quarters"));
        users.add(new User("drv2", "drv2pass", "DRIVER", "Efren Reyes", "efren@buildright.ph", "09881234567",
                "Driver Quarters"));

        // Equipment
        items.add(new EquipmentItem("Bulldozer D6", "MACHINE", "BULLDOZER", 4500, 2, true, true, 1500,
                "Heavy earthmoving dozer"));
        items.add(new EquipmentItem("Excavator 320C", "MACHINE", "EXCAVATOR", 5000, 2, true, true, 2000,
                "20-ton hydraulic excavator"));
        items.add(new EquipmentItem("Backhoe Loader", "MACHINE", "BACKHOE", 3500, 3, true, true, 1200,
                "Multi-purpose backhoe loader"));
        items.add(
                new EquipmentItem("Concrete Mixer", "MACHINE", "MIXER", 1200, 4, false, true, 500, "350L drum mixer"));
        items.add(new EquipmentItem("Plate Compactor", "TOOL", "COMPACTOR", 800, 5, false, false, 0,
                "Walk-behind compactor"));
        items.add(new EquipmentItem("Tile Cutter", "TOOL", "TILE_CUTTER", 400, 6, false, false, 0,
                "14-inch tile cutter"));
        items.add(new EquipmentItem("Angle Grinder", "TOOL", "GRINDER", 250, 10, false, false, 0,
                "4.5-inch angle grinder"));
        items.add(new EquipmentItem("Jackhammer", "TOOL", "JACKHAMMER", 600, 5, false, true, 300,
                "Electric demolition hammer"));

        // Operators (linked to users index 4,5,6 → userId 5,6,7)
        operators.add(new Operator("Carlos Mendoza", "BULLDOZER", 850, 5));
        operators.add(new Operator("Ramon Villanueva", "EXCAVATOR", 900, 6));
        operators.add(new Operator("Eddie Castillo", "BACKHOE", 800, 7));

        // Delivery Agents (linked to users index 7,8 → userId 8,9)
        agents.add(new DeliveryAgent("Manny Pacquiao", "FLATBED", "ABC-1234", 1200, 8));
        agents.add(new DeliveryAgent("Efren Reyes", "TRUCK", "XYZ-5678", 1100, 9));

        saveAll();
    }

    public void saveAll() {
        FileManager.saveAll(users, items, rentals, payments, operators, agents);
    }

    // ==================== USER ====================
    public void addUser(User u) {
        users.add(u);
        saveAll();
    }

    public User findUserById(int id) {
        return users.stream().filter(u -> u.getUserId() == id).findFirst().orElse(null);
    }

    public User findUserByUsername(String n) {
        return users.stream().filter(u -> u.getUsername().equalsIgnoreCase(n)).findFirst().orElse(null);
    }

    public User findUserByEmail(String e) {
        return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(e)).findFirst().orElse(null);
    }

    public boolean removeUser(int id) {
        boolean r = users.removeIf(u -> u.getUserId() == id);
        if (r)
            saveAll();
        return r;
    }

    public void printAllUsers(String roleFilter) {
        List<User> filtered = users.stream()
                .filter(u -> roleFilter == null || u.getRole().equalsIgnoreCase(roleFilter))
                .collect(Collectors.toList());
        if (filtered.isEmpty()) {
            System.out.println("  (none found)");
            return;
        }
        filtered.forEach(u -> System.out.println("  " + u));
    }

    // ==================== EQUIPMENT ====================
    public void addItem(EquipmentItem i) {
        items.add(i);
        saveAll();
    }

    public EquipmentItem findItemById(int id) {
        return items.stream().filter(i -> i.getItemId() == id).findFirst().orElse(null);
    }

    public boolean removeItem(int id) {
        boolean r = items.removeIf(i -> i.getItemId() == id);
        if (r)
            saveAll();
        return r;
    }

    public void printAvailableItems() {
        System.out.println("\n  ======== MACHINES ========");
        items.stream().filter(i -> i.isMachine() && i.isAvailable() && i.isActive())
                .forEach(i -> System.out.println("  " + i));
        System.out.println("\n  ======== TOOLS ========");
        items.stream().filter(i -> !i.isMachine() && i.isAvailable() && i.isActive())
                .forEach(i -> System.out.println("  " + i));
    }

    public void printAllItems() {
        System.out.println("\n  ======== MACHINES ========");
        items.stream().filter(EquipmentItem::isMachine).forEach(i -> System.out.println("  " + i));
        System.out.println("\n  ======== TOOLS ========");
        items.stream().filter(i -> !i.isMachine()).forEach(i -> System.out.println("  " + i));
    }

    public int countAvailableItems() {
        return (int) items.stream().filter(i -> i.isAvailable() && i.isActive()).count();
    }

    // ==================== RENTAL ====================
    public void addRental(Rental r) {
        rentals.add(r);
        saveAll();
    }

    public Rental findRentalById(int id) {
        return rentals.stream().filter(r -> r.getRentalId() == id).findFirst().orElse(null);
    }

    public void saveRental() {
        saveAll();
    } // call after modifying a rental

    public void printAllRentals() {
        if (rentals.isEmpty()) {
            System.out.println("  (no rentals on record)");
            return;
        }
        rentals.forEach(r -> printRentalFull(r));
    }

    public void printRentalsByStatus(String status) {
        List<Rental> filtered = rentals.stream()
                .filter(r -> r.getStatus().equalsIgnoreCase(status)).collect(Collectors.toList());
        if (filtered.isEmpty()) {
            System.out.println("  (none with status: " + status + ")");
            return;
        }
        filtered.forEach(r -> printRentalFull(r));
    }

    public void printRentalsByCustomer(int custId) {
        List<Rental> filtered = rentals.stream()
                .filter(r -> r.getCustomerId() == custId).collect(Collectors.toList());
        if (filtered.isEmpty()) {
            System.out.println("  (no rentals for your account)");
            return;
        }
        filtered.forEach(r -> printRentalFull(r));
    }

    // Filter by customer AND multiple statuses (e.g. PENDING or AWAITING_APPROVAL)
    public void printRentalsByCustomerAndStatuses(int custId, String... statuses) {
        List<String> statusList = java.util.Arrays.asList(statuses);
        List<Rental> filtered = rentals.stream()
                .filter(r -> r.getCustomerId() == custId && statusList.contains(r.getStatus()))
                .collect(Collectors.toList());
        if (filtered.isEmpty()) {
            System.out.println("  (no matching rentals)");
            return;
        }
        filtered.forEach(r -> printRentalFull(r));
    }

    public void printRentalsByOperator(int opId) {
        List<Rental> filtered = rentals.stream()
                .filter(r -> r.getOperatorId() == opId).collect(Collectors.toList());
        if (filtered.isEmpty()) {
            System.out.println("  (no jobs assigned)");
            return;
        }
        filtered.forEach(r -> printRentalFull(r));
    }

    public void printRentalsByAgent(int agId) {
        List<Rental> filtered = rentals.stream()
                .filter(r -> r.getAgentId() == agId).collect(Collectors.toList());
        if (filtered.isEmpty()) {
            System.out.println("  (no deliveries assigned)");
            return;
        }
        filtered.forEach(r -> printRentalFull(r));
    }

    public int countRentalsByStatus(String s) {
        return (int) rentals.stream().filter(r -> r.getStatus().equalsIgnoreCase(s)).count();
    }

    // NEW: revenue summary per item
    public void printItemUsageReport() {
        System.out.println("\n  Item Usage Report:");
        Map<Integer, Long> countMap = rentals.stream()
                .filter(r -> r.getStatus().equals("RETURNED"))
                .collect(Collectors.groupingBy(Rental::getItemId, Collectors.counting()));
        countMap.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .forEach(e -> {
                    EquipmentItem it = findItemById(e.getKey());
                    System.out.printf("  %-24s : %d completed rental(s)%n",
                            it != null ? it.getName() : "Item#" + e.getKey(), e.getValue());
                });
    }

    private void printRentalFull(Rental r) {
        EquipmentItem item = findItemById(r.getItemId());
        User cust = findUserById(r.getCustomerId());
        System.out.printf("  %s%n", r);
        System.out.printf("    Equipment  : %s x%d units%n",
                item != null ? item.getName() : "?", r.getQuantity());
        System.out.printf("    Customer   : %s | %s%n",
                cust != null ? cust.getFullName() : "?", cust != null ? cust.getContact() : "?");
        if (r.isNeedsOperator() && r.getOperatorId() > 0) {
            Operator op = findOperatorById(r.getOperatorId());
            System.out.printf("    Operator   : %s [%s]%n",
                    op != null ? op.getName() : "?", op != null ? op.getWorkStatus() : "?");
        }
        if (r.isNeedsDelivery()) {
            System.out.printf("    Deliver to : %s%n", r.getDeliveryAddress());
            if (r.getAgentId() > 0) {
                DeliveryAgent ag = findAgentById(r.getAgentId());
                System.out.printf("    Driver     : %s [%s]%n",
                        ag != null ? ag.getName() : "?", ag != null ? ag.getWorkStatus() : "?");
            } else if (r.getAgentId() < 0) {
                Operator op = findOperatorById(-r.getAgentId());
                System.out.printf("    Driver(Op) : %s [%s]%n",
                        op != null ? op.getName() : "?", op != null ? op.getWorkStatus() : "?");
            }
        }
        if (!r.getRemarks().isEmpty())
            System.out.printf("    Remarks    : %s%n", r.getRemarks());
        System.out.printf("    Created    : %s  | Updated: %s%n",
                r.getCreatedAtStr(), r.getUpdatedAtStr());
        System.out.println();
    }

    // ==================== PAYMENT ====================
    public void addPayment(Payment p) {
        payments.add(p);
        saveAll();
    }

    public Payment findPaymentByRentalId(int rid) {
        return payments.stream().filter(p -> p.getRentalId() == rid).findFirst().orElse(null);
    }

    public void savePayment() {
        saveAll();
    }

    public void printAllPayments() {
        if (payments.isEmpty()) {
            System.out.println("  (no payments)");
            return;
        }
        double revenue = 0;
        for (Payment p : payments) {
            System.out.println("  " + p);
            if (p.getStatus().equals("PAID"))
                revenue += p.getTotalAmount();
        }
        System.out.printf("%n  Total Revenue Collected : PHP %,.2f%n", revenue);
    }

    public void printPaymentsByCustomer(int custId) {
        boolean found = false;
        for (Rental r : rentals) {
            if (r.getCustomerId() == custId) {
                Payment p = findPaymentByRentalId(r.getRentalId());
                if (p != null) {
                    System.out.println("  " + p);
                    found = true;
                }
            }
        }
        if (!found)
            System.out.println("  (no payment records)");
    }

    // NEW: monthly revenue report
    public void printMonthlyRevenue() {
        Map<String, Double> monthly = new LinkedHashMap<>();
        DateTimeFormatter mFmt = DateTimeFormatter.ofPattern("MM/yyyy");
        for (Payment p : payments) {
            if (!p.getStatus().equals("PAID"))
                continue;
            // parse paymentDate dd/MM/yyyy
            String[] pts = p.getPaymentDate().split("/");
            if (pts.length < 3)
                continue;
            String key = pts[1] + "/" + pts[2];
            monthly.merge(key, p.getTotalAmount(), Double::sum);
        }
        if (monthly.isEmpty()) {
            System.out.println("  (no paid payments yet)");
            return;
        }
        System.out.println("\n  Monthly Revenue:");
        monthly.forEach((k, v) -> System.out.printf("  %s : PHP %,.2f%n", k, v));
    }

    // ==================== OPERATOR ====================
    public void addOperator(Operator op) {
        operators.add(op);
        saveAll();
    }

    public Operator findOperatorById(int id) {
        return operators.stream().filter(o -> o.getOperatorId() == id).findFirst().orElse(null);
    }

    public Operator findOperatorByUserId(int uid) {
        return operators.stream().filter(o -> o.getLinkedUserId() == uid).findFirst().orElse(null);
    }

    public Operator findAvailableOperator(String t) {
        return operators.stream()
                .filter(o -> o.isAvailable() && o.getSpecialization().equalsIgnoreCase(t))
                .findFirst()
                .orElse(operators.stream().filter(o -> o.isAvailable() && o.getSpecialization().equals("GENERAL"))
                        .findFirst().orElse(null));
    }

    public Operator findAvailableOperatorForDelivery() {
        return operators.stream().filter(Operator::isAvailable).findFirst().orElse(null);
    }

    public void printAllOperators() {
        if (operators.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        operators.forEach(o -> System.out.println("  " + o));
    }

    // ==================== DELIVERY AGENT ====================
    public void addAgent(DeliveryAgent a) {
        agents.add(a);
        saveAll();
    }

    public DeliveryAgent findAgentById(int id) {
        return agents.stream().filter(a -> a.getAgentId() == id).findFirst().orElse(null);
    }

    public DeliveryAgent findAgentByUserId(int uid) {
        return agents.stream().filter(a -> a.getLinkedUserId() == uid).findFirst().orElse(null);
    }

    public DeliveryAgent findAvailableAgent() {
        return agents.stream().filter(DeliveryAgent::isAvailable).findFirst().orElse(null);
    }

    public void printAllAgents() {
        if (agents.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        agents.forEach(a -> System.out.println("  " + a));
    }

    // ==================== SEARCH (NEW) ====================
    public void searchItems(String keyword) {
        String kw = keyword.toLowerCase();
        List<EquipmentItem> res = items.stream()
                .filter(i -> i.getName().toLowerCase().contains(kw)
                        || i.getType().toLowerCase().contains(kw)
                        || i.getCategory().toLowerCase().contains(kw)
                        || i.getDescription().toLowerCase().contains(kw))
                .collect(Collectors.toList());
        if (res.isEmpty()) {
            System.out.println("  (no items match '" + keyword + "')");
            return;
        }
        res.forEach(i -> System.out.println("  " + i));
    }

    public void searchCustomers(String keyword) {
        String kw = keyword.toLowerCase();
        users.stream()
                .filter(u -> u.getRole().equals("CUSTOMER")
                        && (u.getFullName().toLowerCase().contains(kw)
                                || u.getEmail().toLowerCase().contains(kw)
                                || u.getContact().contains(kw)))
                .forEach(u -> System.out.println("  " + u));
    }
}