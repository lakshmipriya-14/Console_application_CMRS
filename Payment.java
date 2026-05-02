import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================================================================
// Payment - invoice for each rental
// Status: PENDING | PAID | REFUNDED
// Method: CASH | GCASH | BANK_TRANSFER
// ================================================================
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static int counter = 1;

    private int paymentId;
    private int rentalId;
    private double baseAmount;
    private double operatorFee;
    private double deliveryFee;
    private double totalAmount;
    private String status;
    private String method;
    private String paymentDate;
    private String referenceNo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Payment(int rentalId, double base, double opFee, double delFee) {
        this.paymentId = counter++;
        this.rentalId = rentalId;
        this.baseAmount = base;
        this.operatorFee = opFee;
        this.deliveryFee = delFee;
        this.totalAmount = base + opFee + delFee;
        this.status = "PENDING";
        this.method = "";
        this.referenceNo = "";
        this.paymentDate = "";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public static void setCounter(int c) {
        counter = c;
    }

    public static int getCounter() {
        return counter;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public int getRentalId() {
        return rentalId;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getOperatorFee() {
        return operatorFee;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getMethod() {
        return method;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    public String getUpdatedAtStr() {
        return updatedAt.format(FMT);
    }

    public String getCreatedAtStr() {
        return createdAt.format(FMT);
    }

    public void markPaid(String method, String ref, String date) {
        this.method = method;
        this.referenceNo = ref;
        this.paymentDate = date;
        this.status = "PAID";
        this.updatedAt = java.time.LocalDateTime.now();
    }

    public void refund() {
        this.status = "REFUNDED";
        this.updatedAt = java.time.LocalDateTime.now();
    }

    public void addExtensionCharge(double addBase, double addOp) {
        baseAmount += addBase;
        operatorFee += addOp;
        totalAmount = baseAmount + operatorFee + deliveryFee;
        updatedAt = java.time.LocalDateTime.now();
    }

    // Used by FileManager to restore saved data
    public void setIdDirectly(int id) {
        this.paymentId = id;
    }

    public void setTotalDirectly(double t) {
        this.totalAmount = t;
    }

    public void setStatusDirectly(String s) {
        this.status = s;
    }

    public void restorePaymentDetails(String method, String date, String ref) {
        this.method = method;
        this.paymentDate = date;
        this.referenceNo = ref;
    }

    public void setTimestamps(java.time.LocalDateTime created, java.time.LocalDateTime updated) {
        this.createdAt = created;
        this.updatedAt = updated;
    }

    public void printReceipt() {
        System.out.println("\n  =========== OFFICIAL RECEIPT ===========");
        System.out.printf("  Receipt No.  : PAY#%d%n", paymentId);
        System.out.printf("  Rental Ref   : RNT#%d%n", rentalId);
        System.out.printf("  Generated    : %s%n", getCreatedAtStr());
        System.out.println("  ----------------------------------------");
        System.out.printf("  Base Rental  : PHP %,12.2f%n", baseAmount);
        if (operatorFee > 0)
            System.out.printf("  Operator Fee : PHP %,12.2f%n", operatorFee);
        if (deliveryFee > 0)
            System.out.printf("  Delivery Fee : PHP %,12.2f%n", deliveryFee);
        System.out.println("  ----------------------------------------");
        System.out.printf("  TOTAL DUE    : PHP %,12.2f%n", totalAmount);
        System.out.printf("  Status       : %s%n", status);
        if (!method.isEmpty()) {
            System.out.printf("  Method       : %s%n", method);
            System.out.printf("  Reference #  : %s%n", referenceNo);
            System.out.printf("  Date Paid    : %s%n", paymentDate);
            System.out.printf("  Recorded At  : %s%n", getUpdatedAtStr());
        }
        System.out.println("  =========================================");
    }

    @Override
    public String toString() {
        return String.format("PAY#%-3d | RNT#%-4d | PHP%,12.2f | %-9s | %-14s | Updated:%s",
                paymentId, rentalId, totalAmount, status,
                method.isEmpty() ? "UNPAID" : method, getUpdatedAtStr());
    }
}