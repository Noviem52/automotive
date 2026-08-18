package automotive.model;

/**
 * Service class - represents a type of automotive service offered.
 * Managers can set and update prices.
 */
public class Service {
    private String serviceId;
    private String serviceName;
    private String description;
    private double price;
    private String category; 

    public Service(String serviceId, String serviceName, String description,
                   double price, String category) {
        this.serviceId   = serviceId;
        this.serviceName = serviceName;
        this.description = description;
        this.price       = price;
        this.category    = category;
    }

    /** Converts to pipe-delimited string for file storage */
    public String toFileString() {
        return serviceId + "|" + serviceName + "|" + description + "|" + price + "|" + category;
    }

    /** Creates a Service from a file line */
    public static Service fromFileString(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 5) return null;
        return new Service(parts[0], parts[1], parts[2],
                           Double.parseDouble(parts[3]), parts[4]);
    }

    // Getters and Setters
    public String getServiceId()             { return serviceId; }
    public String getServiceName()           { return serviceName; }
    public void   setServiceName(String n)   { this.serviceName = n; }
    public String getDescription()           { return description; }
    public void   setDescription(String d)   { this.description = d; }
    public double getPrice()                 { return price; }
    public void   setPrice(double price)     { this.price = price; }
    public String getCategory()              { return category; }
    public void   setCategory(String c)      { this.category = c; }

    @Override
    public String toString() {
        return serviceName + " - RM " + String.format("%.2f", price);
    }
}
