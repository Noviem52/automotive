package automotive.model;

/**
 * OOP CONCEPT: INTERFACE IMPLEMENTATION
 * Appointment implements Reportable, which means it must provide getSummary() and getId().
 * This allows different reportable objects to be handled in a common way.
 */
public final class Appointment implements Reportable {
    private final String appointmentId;
    private final String customerId;
    private String customerName;
    private String technicianId;
    private String technicianName;
    private String serviceType;
    private String problemSeverity;   
    private int durationHours;        
    private String appointmentDate;   
    private String appointmentTime;   
    private String status;          
    private String vehiclePlate;
    private String vehicleModel;
    private String notes;
    private double estimatedCost;

    // Status constants
    public static final String STATUS_PENDING     = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED   = "COMPLETED";
    public static final String STATUS_CANCELLED   = "CANCELLED";

    public static final String SEVERITY_PENDING = "Pending Inspection";
    public static final String SEVERITY_MINOR   = "Minor";
    public static final String SEVERITY_MAJOR   = "Major";

    public Appointment(String appointmentId, String customerId, String customerName,
                       String technicianId, String technicianName, String serviceType,
                       String appointmentDate, String appointmentTime, String status,
                       String vehiclePlate, String vehicleModel, String notes, double estimatedCost) {
        this(appointmentId, customerId, customerName, technicianId, technicianName, serviceType,
             SEVERITY_PENDING, 1, appointmentDate, appointmentTime, status,
             vehiclePlate, vehicleModel, notes, estimatedCost);
    }

    public Appointment(String appointmentId, String customerId, String customerName,
                       String technicianId, String technicianName, String serviceType,
                       String problemSeverity, int durationHours,
                       String appointmentDate, String appointmentTime, String status,
                       String vehiclePlate, String vehicleModel, String notes, double estimatedCost) {
        this.appointmentId   = appointmentId;
        this.customerId      = customerId;
        this.customerName    = customerName;
        this.technicianId    = technicianId;
        this.technicianName  = technicianName;
        this.serviceType     = serviceType;
        setProblemSeverity(problemSeverity);
        setDurationHours(durationHours);
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status          = status;
        this.vehiclePlate    = vehiclePlate;
        this.vehicleModel    = vehicleModel;
        this.notes           = notes;
        this.estimatedCost   = estimatedCost;
    }

    public String toFileString() {
        String safeNotes = (notes == null ? "" : notes)
                .replace("|", ";")
                .replace("\n", "<<BR>>")
                .replace("\r", "");
        return appointmentId + "|" + customerId + "|" + customerName + "|"
                + technicianId + "|" + technicianName + "|" + serviceType + "|"
                + problemSeverity + "|" + durationHours + "|"
                + appointmentDate + "|" + appointmentTime + "|" + status + "|"
                + vehiclePlate + "|" + vehicleModel + "|" + safeNotes + "|" + estimatedCost;
    }

    public static Appointment fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        try {   
            if (parts.length >= 15) {
                String notes = parts[13].replace("<<BR>>", "\n");
                return new Appointment(
                        parts[0], parts[1], parts[2], parts[3], parts[4], parts[5],
                        parts[6], Integer.parseInt(parts[7]),
                        parts[8], parts[9], parts[10], parts[11], parts[12],
                        notes, Double.parseDouble(parts[14])
                );
            }
            if (parts.length >= 13) {
                String notes = parts[11].replace("<<BR>>", "\n");
                int duration = extractDurationFromNotes(notes);
                String severity = duration == 3 ? SEVERITY_MAJOR : SEVERITY_PENDING;
                return new Appointment(
                        parts[0], parts[1], parts[2], parts[3], parts[4],
                        parts[5], severity, duration, parts[6], parts[7], parts[8], parts[9],
                        parts[10], notes, Double.parseDouble(parts[12])
                );
            }
            return null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static int extractDurationFromNotes(String notes) {
        String n = notes == null ? "" : notes.toLowerCase();
        if (n.contains("3 hour")) return 3;
        return 1;
    }

    @Override
    public String getSummary() {
        return String.format("[%s] %s | Severity: %s | Duration: %d hour(s) | Customer: %s | Tech: %s | Status: %s | RM %.2f",
                appointmentId, serviceType, problemSeverity, durationHours, customerName,
                technicianName, status, estimatedCost);
    }

    @Override
    public String getId() { return appointmentId; }

    public String getAppointmentId()          { return appointmentId; }
    public String getCustomerId()             { return customerId; }
    public String getCustomerName()           { return customerName; }
    public void   setCustomerName(String n)   { this.customerName = n; }
    public String getTechnicianId()           { return technicianId; }
    public void   setTechnicianId(String id)  { this.technicianId = id; }
    public String getTechnicianName()         { return technicianName; }
    public void   setTechnicianName(String n) { this.technicianName = n; }
    public String getServiceType()            { return serviceType; }
    public void   setServiceType(String s)    { this.serviceType = s; }
    public String getProblemSeverity()        { return problemSeverity; }
    public void   setProblemSeverity(String s){
        if (s == null || s.trim().isEmpty()) this.problemSeverity = SEVERITY_PENDING;
        else this.problemSeverity = s.trim();
    }
    public int    getDurationHours()          { return durationHours; }
    public void   setDurationHours(int h)     { this.durationHours = h <= 0 ? 1 : h; }
    public String getAppointmentDate()        { return appointmentDate; }
    public void   setAppointmentDate(String d){ this.appointmentDate = d; }
    public String getAppointmentTime()        { return appointmentTime; }
    public void   setAppointmentTime(String t){ this.appointmentTime = t; }
    public String getStatus()                 { return status; }
    public void   setStatus(String status)    { this.status = status; }
    public String getVehiclePlate()           { return vehiclePlate; }
    public void   setVehiclePlate(String v)   { this.vehiclePlate = v; }
    public String getVehicleModel()           { return vehicleModel; }
    public void   setVehicleModel(String v)   { this.vehicleModel = v; }
    public String getNotes()                  { return notes; }
    public void   setNotes(String notes)      { this.notes = notes; }
    public double getEstimatedCost()          { return estimatedCost; }
    public void   setEstimatedCost(double c)  { this.estimatedCost = c; }
}
