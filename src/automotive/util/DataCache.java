package automotive.util;

import automotive.model.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class DataCache {
    private static final HashMap<String, Appointment> appointmentMap = new HashMap<>();
    private static final HashSet<String> paidAppointmentIds = new HashSet<>();
    private static final HashSet<String> registeredUsernames = new HashSet<>();

    public static void reloadAppointments() {
        appointmentMap.clear();
        List<Appointment> appointments = FileHandler.getAllAppointments();
        for (Appointment appointment : appointments) {
            appointmentMap.put(appointment.getAppointmentId(), appointment);
        }
    }

    public static void reloadPaidSet() {
        paidAppointmentIds.clear();
        List<Payment> payments = FileHandler.getAllPayments();
        for (Payment payment : payments) {
            paidAppointmentIds.add(payment.getAppointmentId());
        }
    }

    public static void reloadUsernames() {
        registeredUsernames.clear();
        List<User> users = FileHandler.getAllUsers();
        for (User user : users) {
            registeredUsernames.add(user.getUsername().toLowerCase());
        }
    }

    public static Appointment getAppointmentById(String id) {
        return appointmentMap.get(id);
    }

    public static ArrayList<Appointment> getAllCachedAppointments() {
        return new ArrayList<>(appointmentMap.values());
    }

    public static List<Appointment> getAppointmentsForCustomer(String customerId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointmentMap.values()) {
            if (appointment.getCustomerId().equals(customerId)) {
                result.add(appointment);
            }
        }
        return result;
    }

    public static List<Appointment> getAppointmentsForTechnician(String technicianId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointmentMap.values()) {
            if (technicianId.equals(appointment.getTechnicianId())) {
                result.add(appointment);
            }
        }
        return result;
    }

    public static boolean isAppointmentPaid(String appointmentId) {
        return paidAppointmentIds.contains(appointmentId);
    }

    public static void markAppointmentPaid(String appointmentId) {
        paidAppointmentIds.add(appointmentId);
    }

    public static boolean isUsernameTaken(String username) {
        return registeredUsernames.contains(username.toLowerCase());
    }

    public static HashMap<String, Integer> getTechnicianJobCounts() {
        HashMap<String, Integer> jobCounts = new HashMap<>();
        List<Appointment> appointments = FileHandler.getAllAppointments();
        for (Appointment appointment : appointments) {
            String name = appointment.getTechnicianName();
            if (name == null || name.isEmpty()) {
                continue;
            }
            jobCounts.put(name, jobCounts.getOrDefault(name, 0) + 1);
        }
        return jobCounts;
    }

    public static HashMap<String, Double> getRevenueByService() {
        HashMap<String, Double> revenue = new HashMap<>();
        List<Payment> payments = FileHandler.getAllPayments();
        for (Payment payment : payments) {
            Appointment appointment = getAppointmentById(payment.getAppointmentId());
            String service = appointment != null ? appointment.getServiceType() : "Unknown";
            revenue.put(service, revenue.getOrDefault(service, 0.0) + payment.getAmount());
        }
        return revenue;
    }

    public static List<String> buildReport(List<? extends Reportable> items) {
        List<String> lines = new ArrayList<>();
        for (Reportable item : items) {
            lines.add(item.getSummary());
        }
        return lines;
    }

    public static void initAll() {
        reloadAppointments();
        reloadPaidSet();
        reloadUsernames();
    }
}
