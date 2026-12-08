package dz.appdist.coachhub.model;

/**
 * Domain bean representing a user (COACH or TRAINEE).
 * Plain Java bean - no I/O, no SQL, no HTTP.
 */
public class User {
    private int id;
    private String role;        // "COACH" or "TRAINEE"
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String birthDate; // stored as string for simplicity, or use java.time.LocalDate
    private double heightCm;
    private String passwordHash;
    private String createdAt;
    private boolean isActive;

    // Default constructor
    public User() {}

    // All-args constructor
    public User(int id, String role, String firstName, String lastName, String email,
                String phone, String birthDate, double heightCm, String passwordHash,
                String createdAt, boolean isActive) {
        this.id = id;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.birthDate = birthDate;
        this.heightCm = heightCm;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
        this.isActive = isActive;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }

    public double getHeightCm() { return heightCm; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() {
        return "User{id=" + id + ", role='" + role + "', name=" + firstName + " " + lastName +
                ", email=" + email + ", active=" + isActive + "}";
    }
}