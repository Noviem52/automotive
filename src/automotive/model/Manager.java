package automotive.model;

/**
 * OOP CONCEPT: INHERITANCE
 * Manager class inherits from User.
 * Has full system access including reports and user management.
 */
public class Manager extends User {
    private static final long serialVersionUID = 1L;

    public Manager(String userId, String username, String password,
                   String fullName, String phoneNumber) {
        super(userId, username, password, fullName, phoneNumber, "MANAGER");
    }

    /**
     * OOP CONCEPT: POLYMORPHISM
     * This method overrides User.getDashboardTitle() and returns a Manager-specific title.
     */
    @Override
    public String getDashboardTitle() {
        return "Manager Dashboard - Automotive Service Center";
    }
}
