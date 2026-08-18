package automotive.model;

/**
 * OOP CONCEPT: INHERITANCE
 * CounterStaff class inherits from User.
 * Handles front-desk operations: appointments, billing, customer service.
 */
public class CounterStaff extends User {
    private static final long serialVersionUID = 1L;

    public CounterStaff(String userId, String username, String password,
                        String fullName, String phoneNumber) {
        super(userId, username, password, fullName, phoneNumber, "COUNTER_STAFF");
    }

    /**
     * OOP CONCEPT: POLYMORPHISM
     * This method overrides User.getDashboardTitle() and returns a Counter Staff-specific title.
     */
    @Override
    public String getDashboardTitle() {
        return "Counter Staff Dashboard - Automotive Service Center";
    }
}
