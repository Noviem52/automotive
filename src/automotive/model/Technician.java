package automotive.model;

/**
 * OOP CONCEPT: INHERITANCE
 * Technician class inherits from User.
 * Handles workshop operations: vehicle servicing and job updates.
 */
public class Technician extends User {
    private static final long serialVersionUID = 1L;
    private String specialization; 

    public Technician(String userId, String username, String password,
                      String fullName, String phoneNumber) {
        super(userId, username, password, fullName, phoneNumber, "TECHNICIAN");
        this.specialization = "General";
    }

    public Technician(String userId, String username, String password,
                      String fullName, String phoneNumber, String specialization) {
        super(userId, username, password, fullName, phoneNumber, "TECHNICIAN");
        this.specialization = specialization;
    }

    /**
     * OOP CONCEPT: POLYMORPHISM
     * This method overrides User.getDashboardTitle() and returns a Technician-specific title.
     */
    @Override
    public String getDashboardTitle() {
        return "Technician Dashboard - Automotive Service Center";
    }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
}
