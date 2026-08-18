package automotive.util;

// OOP CONCEPT: PACKAGE
// Utility classes are grouped inside the automotive.util package.

import automotive.model.*;
import java.io.*;
import java.util.*;

/**
 * FileHandler class - handles all reading and writing to .txt files.
 * Central data access layer for the application.
 */
public class FileHandler {

    // File paths for data storage
    private static final String DATA_DIR       = "data/";
    private static final String USERS_FILE     = DATA_DIR + "users.txt";
    private static final String APPTS_FILE     = DATA_DIR + "appointments.txt";
    private static final String PAYMENTS_FILE  = DATA_DIR + "payments.txt";
    private static final String SERVICES_FILE  = DATA_DIR + "services.txt";
    private static final String FEEDBACK_FILE  = DATA_DIR + "feedback.txt";
    private static final String RECEIPTS_FILE  = DATA_DIR + "receipts.txt";

    /** Creates data directory and default files if they don't exist */
    public static void initializeDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String[] files = { USERS_FILE, APPTS_FILE, PAYMENTS_FILE,
                           SERVICES_FILE, FEEDBACK_FILE, RECEIPTS_FILE };
        for (String f : files) {
            File file = new File(f);
            if (!file.exists()) {
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    System.err.println("Could not create file: " + f);
                }
            }
        }
        seedDefaultData();
    }

    /** Adds default admin and sample services on first run */
    private static void seedDefaultData() {
        List<String> users = readLines(USERS_FILE);
        boolean needsSeed = users.isEmpty();
        if (!needsSeed && users.size() == 1 && users.get(0).startsWith("USR")) {
            needsSeed = true;
            try { new java.io.FileWriter(USERS_FILE, false).close(); }
            catch (IOException ignored) {}
        }
        if (needsSeed) {
            writeLineToFile(USERS_FILE, "M001|admin|Admin@123!|System Admin|0123456789|MANAGER");
            System.out.println("Default manager created: admin / Admin@123!");
        }
        List<String> services = readLines(SERVICES_FILE);
        if (services.isEmpty()) {
            writeLineToFile(SERVICES_FILE, "SVC001|Oil Change|Full engine oil replacement|80.00|Maintenance");
            writeLineToFile(SERVICES_FILE, "SVC002|Tyre Rotation|Rotate all 4 tyres|50.00|Maintenance");
            writeLineToFile(SERVICES_FILE, "SVC003|Brake Inspection|Check and adjust brakes|70.00|Inspection");
            writeLineToFile(SERVICES_FILE, "SVC004|Engine Tune-Up|Full engine diagnostic and tune|200.00|Repair");
            writeLineToFile(SERVICES_FILE, "SVC005|AC Service|Air conditioning check and regas|150.00|Maintenance");
        }
    }

    // ─────────────────────────── GENERIC I/O ────────────────────────────

    /** Reads all non-empty lines from a file */
    public static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line.trim());
                }
            }
        } catch (IOException e) {
        }
        return lines;
    }

    /** Writes all lines to a file (overwrites) */
    public static void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to file: " + filePath + " - " + e.getMessage());
        }
    }

    /** Appends a single line to a file */
    public static void writeLineToFile(String filePath, String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error appending to file: " + filePath + " - " + e.getMessage());
        }
    }

    // ─────────────────────────── USER METHODS ───────────────────────────

    /** Returns all users from users.txt */
    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        for (String line : readLines(USERS_FILE)) {
            User u = parseUser(line);
            if (u != null) users.add(u);
        }
        return users;
    }

    /** Parses a line into a User subclass based on role */
    public static User parseUser(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) return null;
        String id = p[0], username = p[1], password = p[2],
               fullName = p[3], phone = p[4], role = p[5];
        switch (role) {
            case "MANAGER":
                return new Manager(id, username, password, fullName, phone);
            case "COUNTER_STAFF":
                return new CounterStaff(id, username, password, fullName, phone);
            case "TECHNICIAN":
                return new Technician(id, username, password, fullName, phone);
            case "CUSTOMER":
                String plate = p.length > 6 ? p[6] : "";
                String model = p.length > 7 ? p[7] : "";
                // ── Loyalty fields (added in v2) ──────────────────────────
                // p[8] = loyalCustomer ("true"/"false"), p[9] = visitCount
                boolean loyal = p.length > 8 && "true".equalsIgnoreCase(p[8]);
                int     visits = 0;
                if (p.length > 9) {
                    try { visits = Integer.parseInt(p[9]); }
                    catch (NumberFormatException ignored) {}
                }
                return new Customer(id, username, password, fullName, phone,
                                    plate, model, loyal, visits);
            default:
                return null;
        }
    }

    /** Finds a user by username and password (login) */
    public static User findUserByCredentials(String username, String password) {
        for (User u : getAllUsers()) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    /** Checks if a username already exists */
    public static boolean usernameExists(String username) {
        for (User u : getAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) return true;
        }
        return false;
    }

    /** Saves a new user to users.txt */
    public static void saveUser(User user) {
        writeLineToFile(USERS_FILE, user.toFileString());
    }

    /** Updates an existing user (matched by userId) */
    public static void updateUser(User updatedUser) {
        List<String> lines = readLines(USERS_FILE);
        List<String> updated = new ArrayList<>();
        for (String line : lines) {
            String[] p = line.split("\\|", -1);
            if (p.length > 0 && p[0].equals(updatedUser.getUserId())) {
                updated.add(updatedUser.toFileString());
            } else {
                updated.add(line);
            }
        }
        writeLines(USERS_FILE, updated);
    }

    /** Deletes a user by userId */
    public static void deleteUser(String userId) {
        List<String> lines = readLines(USERS_FILE);
        List<String> kept  = new ArrayList<>();
        for (String line : lines) {
            String[] p = line.split("\\|", -1);
            if (p.length > 0 && !p[0].equals(userId)) kept.add(line);
        }
        writeLines(USERS_FILE, kept);
    }

    /** Generates the next available user ID */
    /**
     * Generates the next ID for a given role.
     *
     *
     * @param role one of "CUSTOMER", "MANAGER", "COUNTER_STAFF", "TECHNICIAN"
     * @return unique 4-char ID string
     */
    public static String generateUserId(String role) {
        String prefix;
        switch (role.toUpperCase()) {
            case "MANAGER":       prefix = "M"; break;
            case "COUNTER_STAFF": prefix = "S"; break;
            case "TECHNICIAN":    prefix = "T"; break;
            default:              prefix = "C"; break; // CUSTOMER
        }
        int max = 0;
        for (User u : getAllUsers()) {
            String uid = u.getUserId();
            if (uid.length() == 4 && uid.startsWith(prefix)) {
                try {
                    int num = Integer.parseInt(uid.substring(1)); // e.g. "001" → 1
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("%s%03d", prefix, max + 1); // e.g. "C001"
    }

    /** Convenience overload — generates a Customer ID (backward-compatible). */
    public static String generateUserId() {
        return generateUserId("CUSTOMER");
    }

    // ─────────────────────────── APPOINTMENT METHODS ────────────────────

    public static List<Appointment> getAllAppointments() {
        List<Appointment> list = new ArrayList<>();
        for (String line : readLines(APPTS_FILE)) {
            Appointment a = Appointment.fromFileString(line);
            if (a != null) list.add(a);
        }
        return list;
    }

    public static void saveAppointment(Appointment appt) {
        writeLineToFile(APPTS_FILE, appt.toFileString());
    }

    public static void updateAppointment(Appointment updated) {
        List<String> lines   = readLines(APPTS_FILE);
        List<String> updList = new ArrayList<>();
        for (String line : lines) {
            Appointment a = Appointment.fromFileString(line);
            if (a != null && a.getAppointmentId().equals(updated.getAppointmentId())) {
                updList.add(updated.toFileString());
            } else {
                updList.add(line);
            }
        }
        writeLines(APPTS_FILE, updList);
    }

    public static void deleteAppointment(String appointmentId) {
        List<String> lines = readLines(APPTS_FILE);
        List<String> kept  = new ArrayList<>();
        for (String line : lines) {
            Appointment a = Appointment.fromFileString(line);
            if (a == null || !a.getAppointmentId().equals(appointmentId)) kept.add(line);
        }
        writeLines(APPTS_FILE, kept);
    }

    public static String generateAppointmentId() {
        List<Appointment> appts = getAllAppointments();
        int max = 0;
        for (Appointment a : appts) {
            try {
                int num = Integer.parseInt(a.getAppointmentId().replace("APT", ""));
                if (num > max) max = num;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("APT%03d", max + 1);
    }

    // ─────────────────────────── PAYMENT METHODS ────────────────────────

    public static List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        for (String line : readLines(PAYMENTS_FILE)) {
            Payment p = Payment.fromFileString(line);
            if (p != null) list.add(p);
        }
        return list;
    }

    public static void savePayment(Payment payment) {
        writeLineToFile(PAYMENTS_FILE, payment.toFileString());
    }

    public static String generatePaymentId() {
        List<Payment> payments = getAllPayments();
        int max = 0;
        for (Payment p : payments) {
            try {
                int num = Integer.parseInt(p.getPaymentId().replace("PAY", ""));
                if (num > max) max = num;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("PAY%03d", max + 1);
    }

    // ─────────────────────────── SERVICE METHODS ────────────────────────

    public static List<Service> getAllServices() {
        List<Service> list = new ArrayList<>();
        for (String line : readLines(SERVICES_FILE)) {
            Service s = Service.fromFileString(line);
            if (s != null) list.add(s);
        }
        return list;
    }

    public static void saveService(Service service) {
        writeLineToFile(SERVICES_FILE, service.toFileString());
    }

    public static void updateService(Service updated) {
        List<String> lines   = readLines(SERVICES_FILE);
        List<String> updList = new ArrayList<>();
        for (String line : lines) {
            Service s = Service.fromFileString(line);
            if (s != null && s.getServiceId().equals(updated.getServiceId())) {
                updList.add(updated.toFileString());
            } else {
                updList.add(line);
            }
        }
        writeLines(SERVICES_FILE, updList);
    }

    public static void deleteService(String serviceId) {
        List<String> lines = readLines(SERVICES_FILE);
        List<String> kept  = new ArrayList<>();
        for (String line : lines) {
            Service s = Service.fromFileString(line);
            if (s == null || !s.getServiceId().equals(serviceId)) kept.add(line);
        }
        writeLines(SERVICES_FILE, kept);
    }

    public static String generateServiceId() {
        List<Service> services = getAllServices();
        int max = 0;
        for (Service s : services) {
            try {
                int num = Integer.parseInt(s.getServiceId().replace("SVC", ""));
                if (num > max) max = num;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("SVC%03d", max + 1);
    }

    // ─────────────────────────── FEEDBACK METHODS ───────────────────────

    public static List<Feedback> getAllFeedback() {
        List<Feedback> list = new ArrayList<>();
        for (String line : readLines(FEEDBACK_FILE)) {
            Feedback f = Feedback.fromFileString(line);
            if (f != null) list.add(f);
        }
        return list;
    }

    public static void saveFeedback(Feedback feedback) {
        writeLineToFile(FEEDBACK_FILE, feedback.toFileString());
    }

    public static String generateFeedbackId() {
        List<Feedback> feedbacks = getAllFeedback();
        int max = 0;
        for (Feedback f : feedbacks) {
            try {
                int num = Integer.parseInt(f.getFeedbackId().replace("FBK", ""));
                if (num > max) max = num;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("FBK%03d", max + 1);
    }

    // ─────────────────────────── RECEIPT METHODS ────────────────────────

    public static List<Receipt> getAllReceipts() {
        List<Receipt> list = new ArrayList<>();
        for (String line : readLines(RECEIPTS_FILE)) {
            Receipt r = Receipt.fromFileString(line);
            if (r != null) list.add(r);
        }
        return list;
    }

    public static void saveReceipt(Receipt receipt) {
        writeLineToFile(RECEIPTS_FILE, receipt.toFileString());
    }

    public static String generateReceiptId() {
        List<Receipt> receipts = getAllReceipts();
        int max = 0;
        for (Receipt r : receipts) {
            try {
                int num = Integer.parseInt(r.getReceiptId().replace("RCP", ""));
                if (num > max) max = num;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("RCP%03d", max + 1);
    }
}
