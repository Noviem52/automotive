package automotive.model;

/**
 * OOP CONCEPT: INTERFACE
 * Reportable defines a common contract for model classes that can appear in reports.
 * Any class that implements this interface must provide getSummary() and getId().
 */
public interface Reportable {

    /**
     * Returns a readable one-line summary of the object for report display.
     */
    String getSummary();

    /**
     * Returns the unique identifier of the record.
     */
    String getId();
}
