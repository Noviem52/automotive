package automotive.util;


/**
 * Validation class - provides static methods to validate all user inputs.
 * Promotes modularity and reuse throughout the application.
 */
public class Validation {

    /** Checks that a string is not null or blank */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates password strength:
     *   - At least 8 characters
     *   - At least one uppercase letter (A-Z)
     *   - At least one lowercase letter (a-z)
     *   - At least one of the allowed symbols: ! @ # $
     *
     * OOP CONCEPT: ENCAPSULATION — all password rules live here.
     * Every UI just calls isValidPassword(); no rule is duplicated.
     */
    public static boolean isValidPassword(String password) {
        if (!isNotEmpty(password)) return false;
        if (password.length() < 8) return false;
        if (!password.matches(".*[A-Z].*")) return false;   
        if (!password.matches(".*[a-z].*")) return false;
        return password.matches(".*[!@#$].*");
    }

    /*
     * Returns a multi-line description of password requirements.
     */
    public static String getPasswordRequirements() {
        return "At least 8 characters, one uppercase (A-Z), one lowercase (a-z), one symbol (!@#$)";
    }

    /*
     * Returns a specific reason why the password fails, for live inline feedback.

     */
    public static String getPasswordError(String password) {
        if (password == null || password.isEmpty()) return "⚠ Password cannot be empty.";
        if (password.length() < 8)                 return "⚠ At least 8 characters required.";
        if (!password.matches(".*[A-Z].*"))        return "⚠ Must contain at least one uppercase letter (A-Z).";
        if (!password.matches(".*[a-z].*"))        return "⚠ Must contain at least one lowercase letter (a-z).";
        if (!password.matches(".*[!@#$].*"))       return "⚠ Must contain at least one symbol: ! @ # $";
        return "";
    }

    /*
     * Validates Malaysian phone number format.
     * Accepted: 01X-XXXXXXX or 01XXXXXXXXX (10-11 digits starting with 01)
     */
    public static boolean isValidPhone(String phone) {
        if (!isNotEmpty(phone)) return false;
        String cleaned = phone.replaceAll("[-\\s]", "");
        return cleaned.matches("^01[0-9]{8,9}$");
    }

    /** Validates date in YYYY-MM-DD format */
    public static boolean isValidDate(String date) {
        if (!isNotEmpty(date)) return false;
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) return false;
        try {
            String[] parts = date.split("-");
            int year  = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day   = Integer.parseInt(parts[2]);
            if (year < 2000 || year > 2100) return false;
            if (month < 1 || month > 12) return false;
            return !(day < 1 || day > 31);
        } catch (Exception e) {
            return false;
        }
    }

    /** Validates time in HH:MM format (24-hour) */
    public static boolean isValidTime(String time) {
        if (!isNotEmpty(time)) return false;
        if (!time.matches("\\d{2}:\\d{2}")) return false;
        try {
            String[] parts = time.split(":");
            int hour   = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
        } catch (Exception e) {
            return false;
        }
    }

    /** Checks that a value is a positive number */
    public static boolean isPositiveNumber(String value) {
        try {
            double d = Double.parseDouble(value);
            return d > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Checks that a value is a valid rating (1-5) */
    public static boolean isValidRating(String value) {
        try {
            int r = Integer.parseInt(value);
            return r >= 1 && r <= 5;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Validates vehicle plate (e.g., ABC 1234, W 1234 AB) - basic check */
    public static boolean isValidPlate(String plate) {
        return isNotEmpty(plate) && plate.trim().length() >= 3;
    }

    /** Returns a standard error message for empty fields */
    public static String emptyFieldMsg(String fieldName) {
        return fieldName + " cannot be empty.";
    }
}
