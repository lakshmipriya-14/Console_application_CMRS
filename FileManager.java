import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ================================================================
// FileManager - saves and loads all data as plain .txt (CSV) files
// Each file has one record per line, fields separated by | pipe
// Audit log entries within Rental are separated by ~ tilde
// All files are in ./data/ folder — readable in any text editor
// Auto-backup on every save into ./data/backups/
// ================================================================
public class FileManager {

    // File paths
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.txt";
    private static final String ITEMS_FILE = DATA_DIR + "/items.txt";
    private static final String RENTALS_FILE = DATA_DIR + "/rentals.txt";
    private static final String PAYMENTS_FILE = DATA_DIR + "/payments.txt";
    private static final String OPS_FILE = DATA_DIR + "/operators.txt";
    private static final String AGENTS_FILE = DATA_DIR + "/agents.txt";
    private static final String COUNTERS_FILE = DATA_DIR + "/counters.txt";

    // Field separator — pipe | chosen because it won't appear in normal text
    private static final String SEP = "|";
    // Audit log entry separator inside a single field
    private static final String ASEP = "~";

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter BK_FMT = DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");

    // ================================================================
    // INIT — create folders if they don't exist
    // ================================================================
    public static void init() {
        new File(DATA_DIR).mkdirs();
        new File(DATA_DIR + "/backups").mkdirs();
    }

    // ================================================================
    // SAVE ALL
    // ================================================================
    public static void saveAll(List<User> users, List<EquipmentItem> items,
            List<Rental> rentals, List<Payment> payments,
            List<Operator> operators, List<DeliveryAgent> agents) {
        try {
            saveUsers(users);
            saveItems(items);
            saveRentals(rentals);
            savePayments(payments);
            saveOperators(operators);
            saveAgents(agents);
            saveCounters();
            System.out.println("  [SAVED] " +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        } catch (Exception e) {
            System.out.println("  [ERROR] Save failed: " + e.getMessage());
        }
    }

    // ================================================================
    // SAVE INDIVIDUAL FILES
    //
    // Format: users.txt
    // userId|username|password|role|fullName|email|contact|address|active|createdAt|updatedAt
    // ================================================================
    private static void saveUsers(List<User> list) throws Exception {
        backup(USERS_FILE);
        try (BufferedWriter w = new BufferedWriter(new FileWriter(USERS_FILE))) {
            w.write("# userId|username|password|role|fullName|email|contact|address|active|createdAt|updatedAt");
            w.newLine();
            for (User u : list) {
                w.write(join(
                        u.getUserId(), u.getUsername(), u.getPassword(),
                        u.getRole(), u.getFullName(), u.getEmail(),
                        u.getContact(), u.getAddress(), u.isActive(),
                        u.getCreatedAtStr(), u.getUpdatedAtStr()));
                w.newLine();
            }
        }
    }

    // Format: items.txt
    // itemId|name|category|type|dailyRate|totalQty|availableQty|requiresOperator|
    // deliverable|deliveryFee|description|active|forSale|salePrice|createdAt|updatedAt
    private static void saveItems(List<EquipmentItem> list) throws Exception {
        backup(ITEMS_FILE);
        try (BufferedWriter w = new BufferedWriter(new FileWriter(ITEMS_FILE))) {
            w.write("# itemId|name|category|type|dailyRate|totalQty|availQty|requiresOp|deliverable|deliveryFee|description|active|forSale|salePrice|createdAt|updatedAt");
            w.newLine();
            for (EquipmentItem i : list) {
                w.write(join(
                        i.getItemId(), i.getName(), i.getCategory(), i.getType(),
                        i.getDailyRate(), i.getTotalQty(), i.getAvailableQty(),
                        i.requiresOperator(), i.isDeliverable(), i.getDeliveryFee(),
                        i.getDescription(), i.isActive(),
                        i.isForSale(), i.getSalePrice(),
                        i.getCreatedAtStr(), i.getUpdatedAtStr()));
                w.newLine();
            }
        }
    }

    // Format: rentals.txt
    // rentalId|customerId|itemId|qty|operatorId|agentId|startDate|endDate|days|
    // status|needsOp|needsDel|delivAddr|remarks|paymentId|
    // extensionRequested|requestedEndDate|extensionStatus|customerConfirmedDone|
    // createdAt|updatedAt|auditLog(entries joined by ~)
    private static void saveRentals(List<Rental> list) throws Exception {
        backup(RENTALS_FILE);
        try (BufferedWriter w = new BufferedWriter(new FileWriter(RENTALS_FILE))) {
            w.write("# rentalId|custId|itemId|qty|opId|agentId|start|end|days|status|needsOp|needsDel|delivAddr|remarks|payId|extReq|reqEnd|extStatus|custConfirmed|createdAt|updatedAt|auditLog");
            w.newLine();
            for (Rental r : list) {
                // Join audit log entries with ~ separator, escape any | in entries
                String auditStr = "";
                if (r.getAuditLog() != null && !r.getAuditLog().isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (String entry : r.getAuditLog()) {
                        if (sb.length() > 0)
                            sb.append(ASEP);
                        sb.append(entry.replace(SEP, ";").replace(ASEP, ","));
                    }
                    auditStr = sb.toString();
                }
                w.write(join(
                        r.getRentalId(), r.getCustomerId(), r.getItemId(), r.getQuantity(),
                        r.getOperatorId(), r.getAgentId(),
                        r.getStartDate(), r.getEndDate(), r.getDays(),
                        r.getStatus(), r.isNeedsOperator(), r.isNeedsDelivery(),
                        r.getDeliveryAddress().replace(SEP, ";"),
                        r.getRemarks().replace(SEP, ";"),
                        r.getPaymentId(),
                        r.isExtensionRequested(), r.getRequestedEndDate(), r.getExtensionStatus(),
                        r.isCustomerConfirmedDone(),
                        r.getCreatedAtStr(), r.getUpdatedAtStr(),
                        auditStr));
                w.newLine();
            }
        }
    }

    // Format: payments.txt
    // paymentId|rentalId|baseAmount|operatorFee|deliveryFee|totalAmount|status|method|paymentDate|referenceNo|createdAt|updatedAt
    private static void savePayments(List<Payment> list) throws Exception {
        backup(PAYMENTS_FILE);
        try (BufferedWriter w = new BufferedWriter(new FileWriter(PAYMENTS_FILE))) {
            w.write("# payId|rentalId|base|opFee|delFee|total|status|method|payDate|refNo|createdAt|updatedAt");
            w.newLine();
            for (Payment p : list) {
                w.write(join(
                        p.getPaymentId(), p.getRentalId(),
                        p.getBaseAmount(), p.getOperatorFee(), p.getDeliveryFee(), p.getTotalAmount(),
                        p.getStatus(), p.getMethod(),
                        p.getPaymentDate(), p.getReferenceNo(),
                        p.getCreatedAtStr(), p.getUpdatedAtStr()));
                w.newLine();
            }
        }
    }

    // Format: operators.txt
    // operatorId|linkedUserId|name|specialization|dailyRate|available|workStatus|assignedRentalId|assignedRole|createdAt|updatedAt
    private static void saveOperators(List<Operator> list) throws Exception {
        backup(OPS_FILE);
        try (BufferedWriter w = new BufferedWriter(new FileWriter(OPS_FILE))) {
            w.write("# opId|linkedUserId|name|spec|dailyRate|available|workStatus|assignedRentalId|assignedRole|createdAt|updatedAt");
            w.newLine();
            for (Operator o : list) {
                w.write(join(
                        o.getOperatorId(), o.getLinkedUserId(), o.getName(),
                        o.getSpecialization(), o.getDailyRate(), o.isAvailable(),
                        o.getWorkStatus(), o.getAssignedRentalId(), o.getAssignedRole(),
                        o.getCreatedAtStr(), o.getUpdatedAtStr()));
                w.newLine();
            }
        }
    }

    // Format: agents.txt
    // agentId|linkedUserId|name|vehicleType|licenseNo|dailyRate|available|workStatus|assignedRentalId|createdAt|updatedAt
    private static void saveAgents(List<DeliveryAgent> list) throws Exception {
        backup(AGENTS_FILE);
        try (BufferedWriter w = new BufferedWriter(new FileWriter(AGENTS_FILE))) {
            w.write("# agentId|linkedUserId|name|vehicleType|licenseNo|dailyRate|available|workStatus|assignedRentalId|createdAt|updatedAt");
            w.newLine();
            for (DeliveryAgent a : list) {
                w.write(join(
                        a.getAgentId(), a.getLinkedUserId(), a.getName(),
                        a.getVehicleType(), a.getLicenseNo(), a.getDailyRate(),
                        a.isAvailable(), a.getWorkStatus(), a.getAssignedRentalId(),
                        a.getCreatedAtStr(), a.getUpdatedAtStr()));
                w.newLine();
            }
        }
    }

    // Format: counters.txt (plain key=value)
    private static void saveCounters() throws Exception {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(COUNTERS_FILE))) {
            w.write("# ID counters - do not edit manually");
            w.newLine();
            w.write("user=" + User.getCounter());
            w.newLine();
            w.write("item=" + EquipmentItem.getCounter());
            w.newLine();
            w.write("rental=" + Rental.getCounter());
            w.newLine();
            w.write("payment=" + Payment.getCounter());
            w.newLine();
            w.write("operator=" + Operator.getCounter());
            w.newLine();
            w.write("agent=" + DeliveryAgent.getCounter());
            w.newLine();
        }
    }

    // ================================================================
    // LOAD ALL
    // ================================================================
    public static boolean loadAll(List<User> users, List<EquipmentItem> items,
            List<Rental> rentals, List<Payment> payments,
            List<Operator> operators, List<DeliveryAgent> agents) {
        if (!new File(USERS_FILE).exists())
            return false; // first run
        try {
            loadUsers(users);
            loadItems(items);
            loadRentals(rentals);
            loadPayments(payments);
            loadOperators(operators);
            loadAgents(agents);
            loadCounters();
            System.out.println("  [LOADED] Data restored from txt files.");
            return true;
        } catch (Exception e) {
            System.out.println("  [WARN] Load failed: " + e.getMessage());
            users.clear();
            items.clear();
            rentals.clear();
            payments.clear();
            operators.clear();
            agents.clear();
            return false;
        }
    }

    // ================================================================
    // LOAD INDIVIDUAL FILES
    // ================================================================
    private static void loadUsers(List<User> list) throws Exception {
        for (String line : readLines(USERS_FILE)) {
            String[] f = line.split("\\|", -1);
            // userId|username|password|role|fullName|email|contact|address|active|createdAt|updatedAt
            User u = new User(f[1], f[2], f[3], f[4], f[5], f[6], f[7]);
            u.setIdDirectly(Integer.parseInt(f[0]));
            if (!Boolean.parseBoolean(f[8]))
                u.setActive(false);
            u.setTimestamps(parseDateTime(f[9]), parseDateTime(f[10]));
            list.add(u);
        }
    }

    private static void loadItems(List<EquipmentItem> list) throws Exception {
        for (String line : readLines(ITEMS_FILE)) {
            String[] f = line.split("\\|", -1);
            // itemId|name|category|type|dailyRate|totalQty|availQty|requiresOp|
            // deliverable|deliveryFee|description|active|forSale|salePrice|createdAt|updatedAt
            EquipmentItem i = new EquipmentItem(
                    f[1], f[2], f[3],
                    Double.parseDouble(f[4]),
                    Integer.parseInt(f[5]),
                    Boolean.parseBoolean(f[7]),
                    Boolean.parseBoolean(f[8]),
                    Double.parseDouble(f[9]),
                    f[10]);
            i.setIdDirectly(Integer.parseInt(f[0]));
            i.setAvailableQtyDirectly(Integer.parseInt(f[6]));
            if (!Boolean.parseBoolean(f[11]))
                i.setActive(false);
            // forSale (f[12]) and salePrice (f[13]) — new fields
            // Guard with length check so old files without these fields still load
            if (f.length > 13) {
                i.setForSaleDirectly(Boolean.parseBoolean(f[12]),
                        Double.parseDouble(f[13].isEmpty() ? "0" : f[13]));
            }
            i.setTimestamps(parseDateTime(f[f.length - 2]), parseDateTime(f[f.length - 1]));
            list.add(i);
        }
    }

    private static void loadRentals(List<Rental> list) throws Exception {
        for (String line : readLines(RENTALS_FILE)) {
            String[] f = line.split("\\|", -1);
            // rentalId|custId|itemId|qty|opId|agentId|start|end|days|status|
            // needsOp|needsDel|delivAddr|remarks|payId|
            // extReq|reqEnd|extStatus|custConfirmed|createdAt|updatedAt|auditLog
            Rental r = new Rental(
                    Integer.parseInt(f[1]), // customerId
                    Integer.parseInt(f[2]), // itemId
                    Integer.parseInt(f[3]), // quantity
                    f[6], f[7], // startDate, endDate
                    Integer.parseInt(f[8]), // days
                    Boolean.parseBoolean(f[10]), // needsOperator
                    Boolean.parseBoolean(f[11]), // needsDelivery
                    f[12]); // deliveryAddress
            r.setIdDirectly(Integer.parseInt(f[0]));
            r.setOperatorId(Integer.parseInt(f[4]));
            r.setAgentId(Integer.parseInt(f[5]));
            r.setStatusDirectly(f[9]);
            r.setRemarksDirectly(f[13]);
            r.setPaymentId(Integer.parseInt(f[14]));
            r.setExtensionRequestedDirectly(
                    Boolean.parseBoolean(f[15]), f[16], f[17]);
            r.setCustomerConfirmedDone(Boolean.parseBoolean(f[18]));
            r.setTimestamps(parseDateTime(f[19]), parseDateTime(f[20]));
            // restore audit log
            if (f.length > 21 && !f[21].isEmpty()) {
                String[] entries = f[21].split(ASEP, -1);
                for (String entry : entries)
                    r.addAuditEntryDirectly(entry);
            }
            list.add(r);
        }
    }

    private static void loadPayments(List<Payment> list) throws Exception {
        for (String line : readLines(PAYMENTS_FILE)) {
            String[] f = line.split("\\|", -1);
            // payId|rentalId|base|opFee|delFee|total|status|method|payDate|refNo|createdAt|updatedAt
            Payment p = new Payment(
                    Integer.parseInt(f[1]),
                    Double.parseDouble(f[2]),
                    Double.parseDouble(f[3]),
                    Double.parseDouble(f[4]));
            p.setIdDirectly(Integer.parseInt(f[0]));
            p.setTotalDirectly(Double.parseDouble(f[5]));
            p.setStatusDirectly(f[6]);
            if (!f[7].isEmpty()) {
                p.restorePaymentDetails(f[7], f[8].isEmpty() ? "" : f[8],
                        f[9].isEmpty() ? "" : f[9]);
            }
            p.setTimestamps(parseDateTime(f[10]), parseDateTime(f[11]));
            list.add(p);
        }
    }

    private static void loadOperators(List<Operator> list) throws Exception {
        for (String line : readLines(OPS_FILE)) {
            String[] f = line.split("\\|", -1);
            // opId|linkedUserId|name|spec|dailyRate|available|workStatus|assignedRentalId|assignedRole|createdAt|updatedAt
            Operator o = new Operator(
                    f[2], f[3],
                    Double.parseDouble(f[4]),
                    Integer.parseInt(f[1]));
            o.setIdDirectly(Integer.parseInt(f[0]));
            o.setAvailableDirectly(Boolean.parseBoolean(f[5]));
            o.setWorkStatusDirectly(f[6], Integer.parseInt(f[7]), f[8]);
            o.setTimestamps(parseDateTime(f[9]), parseDateTime(f[10]));
            list.add(o);
        }
    }

    private static void loadAgents(List<DeliveryAgent> list) throws Exception {
        for (String line : readLines(AGENTS_FILE)) {
            String[] f = line.split("\\|", -1);
            // agentId|linkedUserId|name|vehicleType|licenseNo|dailyRate|available|workStatus|assignedRentalId|createdAt|updatedAt
            DeliveryAgent a = new DeliveryAgent(
                    f[2], f[3], f[4],
                    Double.parseDouble(f[5]),
                    Integer.parseInt(f[1]));
            a.setIdDirectly(Integer.parseInt(f[0]));
            a.setAvailableDirectly(Boolean.parseBoolean(f[6]));
            a.setWorkStatusDirectly(f[7], Integer.parseInt(f[8]));
            a.setTimestamps(parseDateTime(f[9]), parseDateTime(f[10]));
            list.add(a);
        }
    }

    private static void loadCounters() throws Exception {
        File f = new File(COUNTERS_FILE);
        if (!f.exists())
            return;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("#") || line.trim().isEmpty())
                    continue;
                String[] kv = line.split("=", 2);
                if (kv.length < 2)
                    continue;
                int val = Integer.parseInt(kv[1].trim());
                switch (kv[0].trim()) {
                    case "user":
                        User.setCounter(val);
                        break;
                    case "item":
                        EquipmentItem.setCounter(val);
                        break;
                    case "rental":
                        Rental.setCounter(val);
                        break;
                    case "payment":
                        Payment.setCounter(val);
                        break;
                    case "operator":
                        Operator.setCounter(val);
                        break;
                    case "agent":
                        DeliveryAgent.setCounter(val);
                        break;
                }
            }
        }
    }

    // ================================================================
    // HELPERS
    // ================================================================

    // Read all non-comment, non-empty lines from a file
    private static List<String> readLines(String path) throws Exception {
        List<String> lines = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#"))
                    lines.add(line);
            }
        }
        return lines;
    }

    // Join multiple values with | separator
    private static String join(Object... values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0)
                sb.append(SEP);
            sb.append(values[i] == null ? "" : values[i].toString());
        }
        return sb.toString();
    }

    // Parse "dd/MM/yyyy HH:mm:ss" string to LocalDateTime
    private static LocalDateTime parseDateTime(String s) {
        try {
            return LocalDateTime.parse(s, DT_FMT);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }

    // Backup a file before overwriting
    private static void backup(String path) {
        File f = new File(path);
        if (!f.exists())
            return;
        try {
            String bk = DATA_DIR + "/backups/" + f.getName() + "." +
                    LocalDateTime.now().format(BK_FMT) + ".bak";
            Files.copy(f.toPath(), new File(bk).toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ignored) {
        }
    }

    // List recent backup files
    public static void listBackups() {
        File dir = new File(DATA_DIR + "/backups");
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            System.out.println("  (no backups found)");
            return;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
        int show = Math.min(files.length, 10);
        for (int i = 0; i < show; i++)
            System.out.printf("  %s  (%.1f KB)%n",
                    files[i].getName(), files[i].length() / 1024.0);
    }
}