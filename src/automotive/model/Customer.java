package automotive.model;

/**
 * OOP CONCEPT: INHERITANCE
 * Customer extends User, so it reuses common user data such as userId, username,
 * password, fullName, phoneNumber, and role.
 *
 * OOP CONCEPT: ENCAPSULATION
 * Customer-specific vehicle details AND loyalty data are private and accessed
 * only through getters/setters.
 
 */
public class Customer extends User {

    private static final long serialVersionUID = 1L;

    // Vehicle info
    private String vehiclePlate;
    private String vehicleModel;

    // ── Loyalty fields ────────────────────────────────────────────────────
    /**
     * OOP CONCEPT: ENCAPSULATION
     * Private Boolean flag — only changed via setLoyalCustomer().
     * Set to true automatically once visitCount reaches the threshold.
     */
    private boolean loyalCustomer;

    /**
     * Cached number of completed + paid visits.
     * Stored in file so it can be displayed without re-scanning all payments.
     */
    private int visitCount;

    // ── Constructors ──────────────────────────────────────────────────────

    /** Basic constructor — no vehicle, no loyalty yet. */
    public Customer(String userId, String username, String password,
                    String fullName, String phoneNumber) {
        super(userId, username, password, fullName, phoneNumber, "CUSTOMER");
        this.vehiclePlate  = "";
        this.vehicleModel  = "";
        this.loyalCustomer = false;
        this.visitCount    = 0;
    }

    /** Full constructor with vehicle info — used during registration. */
    public Customer(String userId, String username, String password,
                    String fullName, String phoneNumber,
                    String vehiclePlate, String vehicleModel) {
        super(userId, username, password, fullName, phoneNumber, "CUSTOMER");
        this.vehiclePlate  = vehiclePlate;
        this.vehicleModel  = vehicleModel;
        this.loyalCustomer = false;
        this.visitCount    = 0;
    }

    /**
     * Full constructor including loyalty data — used when loading from file.
     *
     * OOP CONCEPT: CONSTRUCTOR OVERLOADING (Polymorphism)
     * Three constructors handle different creation scenarios without
     * duplicating the field-setting logic.
     */
    public Customer(String userId, String username, String password,
                    String fullName, String phoneNumber,
                    String vehiclePlate, String vehicleModel,
                    boolean loyalCustomer, int visitCount) {
        super(userId, username, password, fullName, phoneNumber, "CUSTOMER");
        this.vehiclePlate  = vehiclePlate;
        this.vehicleModel  = vehicleModel;
        this.loyalCustomer = loyalCustomer;
        this.visitCount    = visitCount;
    }

    // ── Polymorphism ──────────────────────────────────────────────────────

    /**
     * OOP CONCEPT: POLYMORPHISM
     * Overrides the abstract method from User with a Customer-specific title.
     */
    @Override
    public String getDashboardTitle() {
        return "Customer Dashboard - Automotive Service Center";
    }

    // ── Vehicle getters / setters ─────────────────────────────────────────

    public String getVehiclePlate() { return vehiclePlate; }
    public void setVehiclePlate(String vehiclePlate) { this.vehiclePlate = vehiclePlate; }

    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }

    // ── Loyalty getters / setters ─────────────────────────────────────────

    /** Returns true if this customer has earned loyal status. */
    public boolean isLoyalCustomer() { return loyalCustomer; }

    /**
     * Sets the loyal flag.
     * Called by LoyaltyService after each payment is saved.
     */
    public void setLoyalCustomer(boolean loyal) { this.loyalCustomer = loyal; }

    /** Returns the cached count of completed paid visits. */
    public int getVisitCount() { return visitCount; }

    /** Updates the cached visit count. Called after each new payment. */
    public void setVisitCount(int count) { this.visitCount = count; }

    /**
     * Returns a display badge for use in tables and panels.
     * Demonstrates a convenience method built on encapsulated state.
     */
    public String getLoyaltyBadge() {
        return loyalCustomer ? "⭐ Loyal" : "Regular";
    }

    // ── File serialisation ────────────────────────────────────────────────

    /**
     * OOP CONCEPT: POLYMORPHISM (method overriding)
     * Overrides toFileString() from User to append Customer-specific
     * fields (vehiclePlate, vehicleModel, loyalCustomer, visitCount).
     *
     * File format:
     *   userId|username|password|fullName|phone|CUSTOMER|plate|model|loyal|visits
     */
    @Override
    public String toFileString() {
        return super.toFileString()
                + "|" + vehiclePlate
                + "|" + vehicleModel
                + "|" + loyalCustomer     // stored as "true" or "false"
                + "|" + visitCount;
    }
}
