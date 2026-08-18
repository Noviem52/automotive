package automotive.model;

/**
 * OOP CONCEPT: INTERFACE IMPLEMENTATION
 * Payment implements Reportable, which means it must provide getSummary() and getId().
 * This allows different reportable objects to be handled in a common way.
 */
public class Payment implements Reportable {
    private String paymentId;
    private String appointmentId;
    private String customerId;
    private String customerName;
    private double amount;
    private String paymentDate;
    private String paymentMethod; // CASH, CARD, ONLINE
    private String status;        // PAID, UNPAID, PARTIAL

    public static final String METHOD_CASH   = "CASH";
    public static final String METHOD_CARD   = "CARD";
    public static final String METHOD_ONLINE = "ONLINE";
    public static final String STATUS_PAID   = "PAID";
    public static final String STATUS_UNPAID = "UNPAID";

    public Payment(String paymentId, String appointmentId, String customerId,
                   String customerName, double amount, String paymentDate,
                   String paymentMethod, String status) {
        this.paymentId     = paymentId;
        this.appointmentId = appointmentId;
        this.customerId    = customerId;
        this.customerName  = customerName;
        this.amount        = amount;
        this.paymentDate   = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status        = status;
    }

    public String toFileString() {
        return paymentId + "|" + appointmentId + "|" + customerId + "|" +
               customerName + "|" + amount + "|" + paymentDate + "|" +
               paymentMethod + "|" + status;
    }

    public static Payment fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 8) return null;
        return new Payment(parts[0], parts[1], parts[2], parts[3],
                           Double.parseDouble(parts[4]), parts[5], parts[6], parts[7]);
    }

    // ── Reportable interface implementation ──────────────────────────────
    /**
     * OOP CONCEPT: POLYMORPHISM
     * This is this class's own version of getSummary() from the Reportable interface.
     */
    @Override
    public String getSummary() {
        return String.format("[%s] Appt: %s | Customer: %s | RM %.2f | Method: %s | Status: %s",
                paymentId, appointmentId, customerName, amount, paymentMethod, status);
    }

    @Override
    public String getId() {
        return paymentId;
    }

    // Getters and Setters
    public String getPaymentId()             { return paymentId; }
    public String getAppointmentId()         { return appointmentId; }
    public String getCustomerId()            { return customerId; }
    public String getCustomerName()          { return customerName; }
    public double getAmount()                { return amount; }
    public void   setAmount(double amount)   { this.amount = amount; }
    public String getPaymentDate()           { return paymentDate; }
    public void   setPaymentDate(String d)   { this.paymentDate = d; }
    public String getPaymentMethod()         { return paymentMethod; }
    public void   setPaymentMethod(String m) { this.paymentMethod = m; }
    public String getStatus()                { return status; }
    public void   setStatus(String status)   { this.status = status; }
}
