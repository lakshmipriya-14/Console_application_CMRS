import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// ================================================================
// Rental - core transaction entity
// Status: PENDING -> APPROVED -> ACTIVE -> RETURNED | REJECTED | CANCELLED
// Includes full audit log of every status change
// ================================================================
public class Rental implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static int counter = 1;

    private int rentalId;
    private int customerId;
    private int itemId;
    private int quantity;
    private int operatorId; // -1 = none
    private int agentId; // -1 = none, negative = operator-as-driver
    private String startDate; // DD/MM/YYYY
    private String endDate;
    private int days;
    private String status;
    private boolean needsOperator;
    private boolean needsDelivery;
    private String deliveryAddress;
    private String remarks;
    private int paymentId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> auditLog;

    // Extension request (customer requests, manager approves)
    private boolean extensionRequested; // customer has a pending extension request
    private String requestedEndDate; // new end date the customer wants
    private String extensionStatus; // NONE | PENDING | APPROVED | REJECTED

    // Job completion 3-step confirmation
    // Step 1: operator/driver marks done (via their menu)
    // Step 2: customer confirms they received/finished (customerConfirmedDone)
    // Step 3: manager/owner finalises return (via Process Return)
    private boolean customerConfirmedDone;

    public Rental(int customerId, int itemId, int quantity,
            String startDate, String endDate, int days,
            boolean needsOperator, boolean needsDelivery,
            String deliveryAddress) {
        this.rentalId = counter++;
        this.customerId = customerId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.operatorId = -1;
        this.agentId = -1;
        this.startDate = startDate;
        this.endDate = endDate;
        this.days = days;
        this.status = "PENDING";
        this.needsOperator = needsOperator;
        this.needsDelivery = needsDelivery;
        this.deliveryAddress = deliveryAddress;
        this.remarks = "";
        this.paymentId = -1;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.auditLog = new ArrayList<>();
        this.extensionRequested = false;
        this.requestedEndDate = "";
        this.extensionStatus = "NONE";
        this.customerConfirmedDone = false;
        addAudit("Rental created. Status: PENDING");
    }

    public static void setCounter(int c) {
        counter = c;
    }

    public static int getCounter() {
        return counter;
    }

    // Getters
    public int getRentalId() {
        return rentalId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getOperatorId() {
        return operatorId;
    }

    public int getAgentId() {
        return agentId;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public int getDays() {
        return days;
    }

    public String getStatus() {
        return status;
    }

    public boolean isNeedsOperator() {
        return needsOperator;
    }

    public boolean isNeedsDelivery() {
        return needsDelivery;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getRemarks() {
        return remarks;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public List<String> getAuditLog() {
        return auditLog;
    }

    public String getCreatedAtStr() {
        return createdAt.format(FMT);
    }

    public String getUpdatedAtStr() {
        return updatedAt.format(FMT);
    }

    // Extension request getters/setters
    public boolean isExtensionRequested() {
        return extensionRequested;
    }

    public String getRequestedEndDate() {
        return requestedEndDate;
    }

    public String getExtensionStatus() {
        return extensionStatus;
    }

    public boolean isCustomerConfirmedDone() {
        return customerConfirmedDone;
    }

    public void requestExtension(String newEndDate) {
        extensionRequested = true;
        requestedEndDate = newEndDate;
        extensionStatus = "PENDING";
        addAudit("Extension requested to: " + newEndDate);
        touch();
    }

    public void approveExtension() {
        extensionStatus = "APPROVED";
        extensionRequested = false;
        addAudit("Extension APPROVED to: " + requestedEndDate);
        touch();
    }

    public void rejectExtension(String reason) {
        extensionStatus = "REJECTED";
        extensionRequested = false;
        addAudit("Extension REJECTED. Reason: " + reason);
        touch();
    }

    public void setCustomerConfirmedDone(boolean v) {
        customerConfirmedDone = v;
        if (v)
            addAudit("Customer confirmed job/delivery is complete.");
        touch();
    }

    // Used by FileManager to restore saved data without triggering audit
    public void setIdDirectly(int id) {
        this.rentalId = id;
    }

    public void setStatusDirectly(String s) {
        this.status = s;
    }

    public void setRemarksDirectly(String r) {
        this.remarks = r;
    }

    public void setExtensionRequestedDirectly(boolean req, String reqEnd, String extStatus) {
        this.extensionRequested = req;
        this.requestedEndDate = reqEnd;
        this.extensionStatus = extStatus;
    }

    public void addAuditEntryDirectly(String entry) {
        if (auditLog == null)
            auditLog = new java.util.ArrayList<>();
        auditLog.add(entry);
    }

    public void setTimestamps(java.time.LocalDateTime created, java.time.LocalDateTime updated) {
        this.createdAt = created;
        this.updatedAt = updated;
    }

    // Setters with audit
    public void setStatus(String s) {
        addAudit("Status changed: " + status + " -> " + s);
        status = s;
        touch();
    }

    public void setOperatorId(int id) {
        operatorId = id;
        touch();
    }

    public void setAgentId(int id) {
        agentId = id;
        touch();
    }

    public void setPaymentId(int id) {
        paymentId = id;
        touch();
    }

    public void setRemarks(String r) {
        remarks = r;
        if (!r.isEmpty())
            addAudit("Remarks: " + r);
        touch();
    }

    public boolean isActive() {
        return status.equals("ACTIVE") || status.equals("APPROVED");
    }

    public void extendRental(String newEnd, int newDays) {
        addAudit("Extended: " + endDate + " -> " + newEnd + " (" + newDays + " days total)");
        endDate = newEnd;
        days = newDays;
        touch();
    }

    private void addAudit(String msg) {
        String entry = "[" + LocalDateTime.now().format(FMT) + "] " + msg;
        if (auditLog == null)
            auditLog = new ArrayList<>();
        auditLog.add(entry);
    }

    private void touch() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format(
                "RNT#%-3d | Cust#%-3d | Item#%-3d x%d | %s->%s (%dd) | %-9s%s%s",
                rentalId, customerId, itemId, quantity,
                startDate, endDate, days, status,
                needsOperator ? " | OP#" + (operatorId <= 0 ? "TBD" : operatorId) : "",
                needsDelivery ? " | DRV#" + (agentId == -1 ? "TBD" : Math.abs(agentId)) : "");
    }
}