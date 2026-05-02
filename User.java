import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ================================================================
// User - stores every person in the system
// Roles: OWNER | MANAGER | CUSTOMER | OPERATOR | DRIVER
// Implements Serializable so it can be saved to a file
// ================================================================
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static int counter = 1;

    private int userId;
    private String username;
    private String password;
    private String role;
    private String fullName;
    private String email;
    private String contact;
    private String address;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public User(String username, String password, String role,
            String fullName, String email, String contact, String address) {
        this.userId = counter++;
        this.username = username;
        this.password = password;
        this.role = role.toUpperCase();
        this.fullName = fullName;
        this.email = email.toLowerCase().trim();
        this.contact = contact;
        this.address = address;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Used when loading from file to restore counter
    public static void setCounter(int c) {
        counter = c;
    }

    public static int getCounter() {
        return counter;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getContact() {
        return contact;
    }

    public String getAddress() {
        return address;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // Setters — all update the updatedAt timestamp
    public void setPassword(String p) {
        password = p;
        touch();
    }

    public void setActive(boolean a) {
        active = a;
        touch();
    }

    public void setContact(String c) {
        contact = c;
        touch();
    }

    public void setAddress(String a) {
        address = a;
        touch();
    }

    public void setFullName(String n) {
        fullName = n;
        touch();
    }

    // Used by FileManager to restore saved data exactly
    public void setIdDirectly(int id) {
        this.userId = id;
    }

    public void setTimestamps(java.time.LocalDateTime created, java.time.LocalDateTime updated) {
        this.createdAt = created;
        this.updatedAt = updated;
    }

    private void touch() {
        updatedAt = LocalDateTime.now();
    }

    public boolean authenticate(String pw) {
        return password.equals(pw) && active;
    }

    public String getCreatedAtStr() {
        return createdAt.format(FMT);
    }

    public String getUpdatedAtStr() {
        return updatedAt.format(FMT);
    }

    @Override
    public String toString() {
        return String.format(
                "UID:%-3d | %-14s | %-8s | %-20s | %-26s | %-13s | %-9s | Updated: %s",
                userId, username, role, fullName, email, contact,
                active ? "ACTIVE" : "INACTIVE", getUpdatedAtStr());
    }
}