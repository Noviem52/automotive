package automotive.model;

/**
 * OOP CONCEPT: ABSTRACTION
 * User is an abstract parent class because the system should not create a generic user.
 * Instead, the system creates specific users such as Customer, Manager, Technician,
 * and CounterStaff.
 *
 * OOP CONCEPT: ENCAPSULATION
 * The user details are declared as private fields. Other classes must use getters and
 * setters to access or update the values safely.
 */
public abstract class User implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    // Encapsulation: private fields hide data from direct outside access.
    private String userId;
    private String username;
    private String password;
    private String fullName;
    private String phoneNumber;
    private String role;

    /**
     * Constructor for common user information used by all child classes.
     */
    public User(String userId, String username, String password,
                String fullName, String phoneNumber, String role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.role = role;
    }

    /**
     * OOP CONCEPT: ABSTRACTION + POLYMORPHISM
     * This abstract method does not have a body here. Each child class must override
     * it with its own dashboard title.
     */
    public abstract String getDashboardTitle();

    // Getters and setters support encapsulation by controlling access to private data.
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    /**
     * Converts user data to a pipe-delimited string for text file storage.
     */
    public String toFileString() {
        return userId + "|" + username + "|" + password + "|" +
               fullName + "|" + phoneNumber + "|" + role;
    }

    @Override
    public String toString() {
        return "User{id=" + userId + ", username=" + username + ", role=" + role + "}";
    }
}
