import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================================================================
// DeliveryAgent - dedicated delivery only, no machine operation
// Created by OWNER or MANAGER only
// ================================================================
public class DeliveryAgent implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static int counter = 1;

    private int agentId;
    private int linkedUserId;
    private String name;
    private String vehicleType;
    private String licenseNo;
    private double dailyRate;
    private boolean available;
    private String workStatus; // IDLE|ON_DELIVERY|DELIVERED|UNAVAILABLE
    private int assignedRentalId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeliveryAgent(String name, String vehicleType, String licenseNo,
            double dailyRate, int linkedUserId) {
        this.agentId = counter++;
        this.name = name;
        this.vehicleType = vehicleType.toUpperCase();
        this.licenseNo = licenseNo.toUpperCase();
        this.dailyRate = dailyRate;
        this.linkedUserId = linkedUserId;
        this.available = true;
        this.workStatus = "IDLE";
        this.assignedRentalId = -1;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public static void setCounter(int c) {
        counter = c;
    }

    public static int getCounter() {
        return counter;
    }

    public int getAgentId() {
        return agentId;
    }

    public int getLinkedUserId() {
        return linkedUserId;
    }

    public String getName() {
        return name;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getWorkStatus() {
        return workStatus;
    }

    public int getAssignedRentalId() {
        return assignedRentalId;
    }

    public String getUpdatedAtStr() {
        return updatedAt.format(FMT);
    }

    public String getCreatedAtStr() {
        return createdAt.format(FMT);
    }

    public void setDailyRate(double r) {
        dailyRate = r;
        touch();
    }

    public void setVehicleType(String v) {
        vehicleType = v.toUpperCase();
        touch();
    }

    public void setLicenseNo(String l) {
        licenseNo = l.toUpperCase();
        touch();
    }

    // Used by FileManager to restore saved data
    public void setIdDirectly(int id) {
        this.agentId = id;
    }

    public void setAvailableDirectly(boolean v) {
        this.available = v;
    }

    public void setWorkStatusDirectly(String status, int rentalId) {
        this.workStatus = status;
        this.assignedRentalId = rentalId;
    }

    public void setTimestamps(java.time.LocalDateTime created, java.time.LocalDateTime updated) {
        this.createdAt = created;
        this.updatedAt = updated;
    }

    private void touch() {
        updatedAt = LocalDateTime.now();
    }

    public void assignDelivery(int rentalId) {
        assignedRentalId = rentalId;
        workStatus = "ON_DELIVERY";
        available = false;
        touch();
    }

    public void markDelivered() {
        if (workStatus.equals("ON_DELIVERY")) {
            workStatus = "DELIVERED";
            touch();
        }
    }

    public void clearJob() {
        assignedRentalId = -1;
        workStatus = "IDLE";
        available = true;
        touch();
    }

    public boolean toggleAvailability() {
        if (workStatus.equals("ON_DELIVERY") || workStatus.equals("DELIVERED"))
            return false;
        available = !available;
        workStatus = available ? "IDLE" : "UNAVAILABLE";
        touch();
        return true;
    }

    @Override
    public String toString() {
        String job = assignedRentalId == -1 ? "None" : "RNT#" + assignedRentalId;
        return String.format(
                "DRV#%-3d | %-20s | Veh:%-8s | Lic:%-10s | PHP%,.2f/day | %-13s | Job:%-10s | Updated:%s",
                agentId, name, vehicleType, licenseNo, dailyRate, workStatus, job, getUpdatedAtStr());
    }
}