package automotive.model;

/**
 * OOP CONCEPT: INTERFACE IMPLEMENTATION
 * Feedback implements Reportable, which means it must provide getSummary() and getId().
 * This allows different reportable objects to be handled in a common way.
 */
public class Feedback implements Reportable {
    private String feedbackId;
    private String customerId;
    private String customerName;
    private String appointmentId;
    private String message;
    private int rating;       
    private String feedbackDate;
    private String type;     

    public static final String TYPE_FEEDBACK  = "FEEDBACK";
    public static final String TYPE_COMPLAINT = "COMPLAINT";

    public Feedback(String feedbackId, String customerId, String customerName,
                    String appointmentId, String message, int rating,
                    String feedbackDate, String type) {
        this.feedbackId    = feedbackId;
        this.customerId    = customerId;
        this.customerName  = customerName;
        this.appointmentId = appointmentId;
        this.message       = message;
        this.rating        = rating;
        this.feedbackDate  = feedbackDate;
        this.type          = type;
    }

    public String toFileString() {
        String safeMsg = (message == null ? "" : message)
                .replace("|", ";")
                .replace("\n", "<<BR>>")
                .replace("\r", "");
        return feedbackId + "|" + customerId + "|" + customerName + "|" +
               appointmentId + "|" + safeMsg + "|" + rating + "|" + feedbackDate + "|" + type;
    }

    public static Feedback fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 8) return null;
        String msg = parts[4].replace("<<BR>>", "\n");
        try {
            return new Feedback(parts[0], parts[1], parts[2], parts[3],
                                msg, Integer.parseInt(parts[5]), parts[6], parts[7]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ── Reportable interface implementation ──────────────────────────────
    /**
     * OOP CONCEPT: POLYMORPHISM
     * This is this class's own version of getSummary() from the Reportable interface.
     */
    @Override
    public String getSummary() {
        return String.format("[%s] %s | Customer: %s | Rating: %d/5 | %s",
                feedbackId, type, customerName, rating, message);
    }

    @Override
    public String getId() {
        return feedbackId;
    }

    // Getters
    public String getFeedbackId()   { return feedbackId; }
    public String getCustomerId()   { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getAppointmentId(){ return appointmentId; }
    public String getMessage()      { return message; }
    public int    getRating()       { return rating; }
    public String getFeedbackDate() { return feedbackDate; }
    public String getType()         { return type; }
}
