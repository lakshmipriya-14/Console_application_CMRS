import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================================================================
// EquipmentItem - machines and tools with full quantity tracking
// ================================================================
public class EquipmentItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static int counter = 1;

    private int itemId;
    private String name;
    private String category; // MACHINE | TOOL
    private String type;
    private double dailyRate;
    private int totalQty;
    private int availableQty;
    private boolean requiresOperator;
    private boolean deliverable;
    private double deliveryFee;
    private String description;
    private boolean active; // soft-delete
    private boolean forSale; // TOOL can also be sold (not just rented)
    private double salePrice; // selling price if forSale = true
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public EquipmentItem(String name, String category, String type,
            double dailyRate, int totalQty,
            boolean requiresOperator, boolean deliverable,
            double deliveryFee, String description) {
        this.itemId = counter++;
        this.name = name;
        this.category = category.toUpperCase();
        this.type = type.toUpperCase();
        this.dailyRate = dailyRate;
        this.totalQty = totalQty;
        this.availableQty = totalQty;
        this.requiresOperator = requiresOperator;
        this.deliverable = deliverable;
        this.deliveryFee = deliveryFee;
        this.description = description;
        this.active = true;
        this.forSale = false; // off by default; owner/manager can enable
        this.salePrice = 0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public static void setCounter(int c) {
        counter = c;
    }

    public static int getCounter() {
        return counter;
    }

    public int getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getType() {
        return type;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public int getTotalQty() {
        return totalQty;
    }

    public int getAvailableQty() {
        return availableQty;
    }

    public boolean requiresOperator() {
        return requiresOperator;
    }

    public boolean isDeliverable() {
        return deliverable;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isMachine() {
        return category.equals("MACHINE");
    }

    public boolean isAvailable() {
        return availableQty > 0 && active;
    }

    public boolean canRent(int qty) {
        return qty >= 1 && qty <= availableQty && active;
    }

    public boolean isForSale() {
        return forSale && !isMachine();
    } // only TOOLS can be sold

    public double getSalePrice() {
        return salePrice;
    }

    public boolean canSell(int qty) {
        return forSale && !isMachine() && qty >= 1 && qty <= availableQty && active;
    }

    public String getUpdatedAtStr() {
        return updatedAt.format(FMT);
    }

    public String getCreatedAtStr() {
        return createdAt.format(FMT);
    }

    public void setName(String n) {
        name = n;
        touch();
    }

    public void setDailyRate(double r) {
        dailyRate = r;
        touch();
    }

    public void setDeliveryFee(double f) {
        deliveryFee = f;
        touch();
    }

    public void setDescription(String d) {
        description = d;
        touch();
    }

    public void setDeliverable(boolean v) {
        deliverable = v;
        touch();
    }

    public void setRequiresOperator(boolean v) {
        requiresOperator = v;
        touch();
    }

    public void setActive(boolean v) {
        active = v;
        touch();
    }

    public void setForSale(boolean v) {
        forSale = v;
        touch();
    }

    public void setSalePrice(double p) {
        salePrice = p;
        touch();
    }

    // Used by FileManager to restore saved data
    public void setIdDirectly(int id) {
        this.itemId = id;
    }

    public void setAvailableQtyDirectly(int qty) {
        this.availableQty = qty;
    }

    public void setForSaleDirectly(boolean v, double price) {
        this.forSale = v;
        this.salePrice = price;
    }

    public void setTimestamps(java.time.LocalDateTime created, java.time.LocalDateTime updated) {
        this.createdAt = created;
        this.updatedAt = updated;
    }

    private void touch() {
        updatedAt = LocalDateTime.now();
    }

    public void rentOut(int qty) {
        if (qty > availableQty)
            throw new RuntimeException("Insufficient stock: only " + availableQty + " available.");
        availableQty -= qty;
        touch();
    }

    public void returnUnits(int qty) {
        availableQty = Math.min(totalQty, availableQty + qty);
        touch();
    }

    public void addStock(int qty) {
        if (qty < 1)
            return;
        totalQty += qty;
        availableQty += qty;
        touch();
    }

    public void removeStock(int qty) {
        if (qty < 1)
            return;
        totalQty = Math.max(0, totalQty - qty);
        availableQty = Math.max(0, availableQty - qty);
        touch();
    }

    @Override
    public String toString() {
        return String.format(
                "Item#%-3d | %-22s | %-7s | %-13s | PHP%,.2f/day | Qty:%d/%d | %-11s%s%s%s | Updated:%s",
                itemId, name, category, type, dailyRate,
                availableQty, totalQty,
                !active ? "INACTIVE" : availableQty > 0 ? "AVAILABLE" : "UNAVAILABLE",
                requiresOperator ? " | NEEDS OP" : "",
                deliverable ? String.format(" | DEL PHP%.0f", deliveryFee) : "",
                forSale ? String.format(" | FOR SALE PHP%,.2f", salePrice) : "",
                getUpdatedAtStr());
    }
}