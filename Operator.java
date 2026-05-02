import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================================================================
// Operator - can operate machines AND drive for deliveries
// Created by OWNER or MANAGER only
// ================================================================
public class Operator implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static int counter = 1;

    private int operatorId;
    private int linkedUserId;
    private String name;
    private String specialization;
    private double dailyRate;
    private boolean available;
    private String workStatus; // IDLE|ON_DUTY|JOB_DONE|UNAVAILABLE
    private int assignedRentalId;
    private String assignedRole; // OPERATOR or DRIVER
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Operator(String name, String specialization,
            double dailyRate, int linkedUserId) {
        this.operatorId = counter++;
        this.name = name;
        this.specialization = specialization.toUpperCase();
        this.dailyRate = dailyRate;
        this.linkedUserId = linkedUserId;
        this.available = true;
        this.workStatus = "IDLE";
        this.assignedRentalId = -1;
        this.assignedRole = "";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public static void setCounter(int c) {
        counter = c;
    }

    public static int getCounter() {
        return counter;
    }

    // Getters
    public int getOperatorId() {
        return operatorId;
    }

    public int getLinkedUserId() {
        return linkedUserId;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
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

    public String getAssignedRole() {
        return assignedRole;
    }

    public String getUpdatedAtStr() {
        return updatedAt.format(FMT);
    }

    public String getCreatedAtStr() {
        return createdAt.format(FMT);
    }

    // Setters
    public void setDailyRate(double r) {
        dailyRate = r;
        touch();
    }

    public void setSpecialization(String s) {
        specialization = s.toUpperCase();
        touch();
    }

    // Used by FileManager to restore saved data
    public void setIdDirectly(int id) {
        this.operatorId = id;
    }

    public void setAvailableDirectly(boolean v) {
        this.available = v;
    }

    public void setWorkStatusDirectly(String status, int rentalId, String role) {
        this.workStatus = status;
        this.assignedRentalId = rentalId;
        this.assignedRole = role;
    }

    public void setTimestamps(java.time.LocalDateTime created, java.time.LocalDateTime updated) {
        this.createdAt = created;
        this.updatedAt = updated;
    }

    private void touch() {
        updatedAt = LocalDateTime.now();
    }

    public void assignAsOperator(int rentalId) {
        assignedRentalId = rentalId;
        assignedRole = "OPERATOR";
        workStatus = "ON_DUTY";
        available = false;
        touch();
    }

    public void assignAsDriver(int rentalId) {
        assignedRentalId = rentalId;
        assignedRole = "DRIVER";
        workStatus = "ON_DUTY";
        available = false;
        touch();
    }

    public void markJobDone() {
        if (workStatus.equals("ON_DUTY")) {
            workStatus = "JOB_DONE";
            touch();
        }
    }

    public void clearJob() {
        assignedRentalId = -1;
        assignedRole = "";
        workStatus = "IDLE";
        available = true;
        touch();
    }

    public boolean toggleAvailability() {
        if (workStatus.equals("ON_DUTY") || workStatus.equals("JOB_DONE"))
            return false;
        available = !available;
        workStatus = available ? "IDLE" : "UNAVAILABLE";
        touch();
        return true;
    }

    @Override
    public String toString() {
        String job = assignedRentalId == -1 ? "None"
                : "RNT#" + assignedRentalId + " as " + assignedRole;
        return String.format(
                "OP#%-3d | %-20s | Spec:%-12s | PHP%,.2f/day | %-13s | Job:%-20s | Updated:%s",
                operatorId, name, specialization,
                dailyRate, workStatus, job, getUpdatedAtStr());
    }
}