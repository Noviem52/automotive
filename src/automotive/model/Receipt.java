package automotive.model;

/**
 * Receipt class - generated after successful payment.
 *
 * LOYALTY FEATURE:
 *   Stores originalAmount and discountAmount so the receipt can show
 *   both the original price and the loyalty discount clearly.
 */
public class Receipt {
    private String receiptId;
    private String paymentId;
    private String appointmentId;
    private String customerId;
    private String customerName;
    private String serviceType;
    private String technicianName;
    private double amount;           // final amount after discount
    private double originalAmount;   // price before loyalty discount
    private double discountAmount;   // how much was saved (0 if not loyal)
    private boolean loyalDiscount;   // was a loyalty discount applied?
    private String paymentMethod;
    private String receiptDate;
    private String vehiclePlate;

    /** Full constructor — used when collecting payment. */
    public Receipt(String receiptId, String paymentId, String appointmentId,
                   String customerId, String customerName, String serviceType,
                   String technicianName, double amount, String paymentMethod,
                   String receiptDate, String vehiclePlate) {
        this(receiptId, paymentId, appointmentId, customerId, customerName,
             serviceType, technicianName, amount, amount, 0.0, false,
             paymentMethod, receiptDate, vehiclePlate);
    }

    /**
     * OOP CONCEPT: CONSTRUCTOR OVERLOADING
     * Loyalty-aware constructor — used when the customer receives a discount.
     */
    public Receipt(String receiptId, String paymentId, String appointmentId,
                   String customerId, String customerName, String serviceType,
                   String technicianName, double amount, double originalAmount,
                   double discountAmount, boolean loyalDiscount,
                   String paymentMethod, String receiptDate, String vehiclePlate) {
        this.receiptId      = receiptId;
        this.paymentId      = paymentId;
        this.appointmentId  = appointmentId;
        this.customerId     = customerId;
        this.customerName   = customerName;
        this.serviceType    = serviceType;
        this.technicianName = technicianName;
        this.amount         = amount;
        this.originalAmount = originalAmount;
        this.discountAmount = discountAmount;
        this.loyalDiscount  = loyalDiscount;
        this.paymentMethod  = paymentMethod;
        this.receiptDate    = receiptDate;
        this.vehiclePlate   = vehiclePlate;
    }

    /**
     * serializes to pipe-delimited string.

     */
    public String toFileString() {
        return receiptId + "|" + paymentId + "|" + appointmentId + "|"
             + customerId + "|" + customerName + "|" + serviceType + "|"
             + technicianName + "|" + amount + "|" + paymentMethod + "|"
             + receiptDate + "|" + vehiclePlate + "|"
             + originalAmount + "|" + discountAmount + "|" + loyalDiscount;
    }

    public static Receipt fromFileString(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 11) return null;
        try {
            double amt      = Double.parseDouble(p[7]);
            double origAmt  = p.length > 11 ? Double.parseDouble(p[11]) : amt;
            double discount = p.length > 12 ? Double.parseDouble(p[12]) : 0.0;
            boolean loyal   = p.length > 13 && "true".equalsIgnoreCase(p[13]);
            return new Receipt(p[0], p[1], p[2], p[3], p[4], p[5], p[6],
                               amt, origAmt, discount, loyal, p[8], p[9], p[10]);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Getters
    public String  getReceiptId()      { return receiptId; }
    public String  getPaymentId()      { return paymentId; }
    public String  getAppointmentId()  { return appointmentId; }
    public String  getCustomerId()     { return customerId; }
    public String  getCustomerName()   { return customerName; }
    public String  getServiceType()    { return serviceType; }
    public String  getTechnicianName() { return technicianName; }
    public double  getAmount()         { return amount; }
    public double  getOriginalAmount() { return originalAmount; }
    public double  getDiscountAmount() { return discountAmount; }
    public boolean isLoyalDiscount()   { return loyalDiscount; }
    public String  getPaymentMethod()  { return paymentMethod; }
    public String  getReceiptDate()    { return receiptDate; }
    public String  getVehiclePlate()   { return vehiclePlate; }

    /**
     * Returns formatted receipt text for display/printing.
     * Includes loyalty discount section when applicable.
     */
    public String getFormattedReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       AUTOMOTIVE SERVICE CENTER        \n");
        sb.append("========================================\n");
        sb.append(String.format("Receipt No : %s%n", receiptId));
        sb.append(String.format("Date       : %s%n", receiptDate));
        sb.append("----------------------------------------\n");
        sb.append(String.format("Customer   : %s%n", customerName));
        sb.append(String.format("Vehicle    : %s%n", vehiclePlate));
        sb.append(String.format("Service    : %s%n", serviceType));
        sb.append(String.format("Technician : %s%n", technicianName));
        sb.append(String.format("Appt ID    : %s%n", appointmentId));
        sb.append("----------------------------------------\n");
        if (loyalDiscount) {
            sb.append(String.format("Original   : RM %.2f%n", originalAmount));
            sb.append(String.format("Discount   : RM %.2f (20%% Loyal Customer)%n", discountAmount));
            sb.append(String.format("Amount Paid: RM %.2f  ⭐ LOYAL DISCOUNT%n", amount));
        } else {
            sb.append(String.format("Amount Paid: RM %.2f%n", amount));
        }
        sb.append(String.format("Method     : %s%n", paymentMethod));
        sb.append("========================================\n");
        if (loyalDiscount) {
            sb.append("  ⭐ Thank you, Loyal Customer! You      \n");
            sb.append(String.format("     saved RM %.2f today.               %n", discountAmount));
        } else {
            sb.append("      Thank you for your business!      \n");
        }
        sb.append("========================================\n");
        return sb.toString();
    }
}
