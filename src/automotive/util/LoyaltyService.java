package automotive.util;

import automotive.model.Customer;
import automotive.model.Payment;
import automotive.model.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * LoyaltyService - handles all loyal customer logic.
 *
 * OOP CONCEPT: MODULARITY
 *   All loyalty rules live in one place. No other class needs to know
 *   HOW loyalty is calculated — they just call these static methods.
 *
 * OOP CONCEPT: ABSTRACTION
 *   Callers get simple answers (isLoyal? applyDiscount?) without
 *   seeing the internal counting or threshold logic.
 *
 * Rules:
 *   - A customer becomes "loyal" after 5 completed + paid visits.
 *   - Loyal customers receive a 20% discount on every future payment.
 *   - Status is re-evaluated each time a payment is collected.
 */
public class LoyaltyService {

    /** Number of completed visits needed to earn loyal status. */
    public static final int    LOYALTY_THRESHOLD    = 5;

    /** Discount percentage applied to every loyal customer payment. */
    public static final double LOYALTY_DISCOUNT_PCT = 20.0;

    // ── Core helpers ──────────────────────────────────────────────────────

    /**
     * Counts how many PAID payments belong to a given customer.
     * Uses ArrayList + loop (OOP: encapsulation of counting logic).
     *
     * @param customerId the customer's userId
     * @return number of completed paid visits
     */
    public static int countVisits(String customerId) {
        int count = 0;
        // ArrayList returned by FileHandler — iterate and count
        List<Payment> allPayments = FileHandler.getAllPayments();
        for (Payment p : allPayments) {
            if (customerId.equals(p.getCustomerId())
                    && Payment.STATUS_PAID.equals(p.getStatus())) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns true if the customer has reached or exceeded the loyalty threshold.
     *
     * @param customerId the customer's userId
     */
    public static boolean isLoyal(String customerId) {
        return countVisits(customerId) >= LOYALTY_THRESHOLD;
    }

    /**
     * Calculates the discounted amount for a loyal customer.
     * Non-loyal customers receive no discount (original amount returned).
     *
     * @param originalAmount base price before discount
     * @param customerId     the customer being charged
     * @return final amount after any applicable discount
     */
    public static double applyDiscount(double originalAmount, String customerId) {
        if (isLoyal(customerId)) {
            return originalAmount * (1.0 - LOYALTY_DISCOUNT_PCT / 100.0);
        }
        return originalAmount;
    }

    /**
     * Returns the discount amount (savings) for display on receipt.
     * Returns 0 if the customer is not loyal.
     */
    public static double getDiscountAmount(double originalAmount, String customerId) {
        if (isLoyal(customerId)) {
            return originalAmount * (LOYALTY_DISCOUNT_PCT / 100.0);
        }
        return 0.0;
    }

    /**
     * Checks whether THIS payment is the one that pushes the customer
     * to loyal status
     * @param customerId
     */
    public static boolean isBecomingLoyalNow(String customerId) {
        return countVisits(customerId) == LOYALTY_THRESHOLD - 1;
    }

    /**
     * Builds a HashMap<customerId, visitCount> for all customers.
     * Used in Manager reports panel.
     *
     * OOP CONCEPT: HashMap usage — key=customerId, value=visit count.
     */
    public static HashMap<String, Integer> buildVisitCountMap() {
        HashMap<String, Integer> map = new HashMap<>();
        // ArrayList of all payments — O(n) single pass
        List<Payment> payments = FileHandler.getAllPayments();
        for (Payment p : payments) {
            if (Payment.STATUS_PAID.equals(p.getStatus())) {
                String cid = p.getCustomerId();
                map.put(cid, map.getOrDefault(cid, 0) + 1);
            }
        }
        return map;
    }

    /**
     * Returns all loyal Customer objects (visit count >= threshold).
     * Returns ArrayList typed as List (OOP: program to interface).
     */
    public static List<Customer> getLoyalCustomers() {
        // HashMap for O(1) lookup per customer
        HashMap<String, Integer> visitMap = buildVisitCountMap();
        List<Customer> loyals = new ArrayList<>();

        for (User u : FileHandler.getAllUsers()) {
            if (u instanceof Customer) {
                Customer c = (Customer) u;
                int visits = visitMap.getOrDefault(c.getUserId(), 0);
                if (visits >= LOYALTY_THRESHOLD) {
                    loyals.add(c);
                }
            }
        }
        return loyals;
    }

    /**
     * Returns a formatted loyalty status string for display.
     * e.g. "⭐ Loyal Customer (8 visits)" or "3 / 5 visits to loyalty"
     */
    public static String getLoyaltyStatusLabel(String customerId) {
        int visits = countVisits(customerId);
        if (visits >= LOYALTY_THRESHOLD) {
            return "⭐ Loyal Customer (" + visits + " visits) — 20% discount applied!";
        }
        int remaining = LOYALTY_THRESHOLD - visits;
        return "🔓 " + visits + " / " + LOYALTY_THRESHOLD + " visits  (" + remaining + " more for loyalty discount)";
    }

    /**
     * Returns a short badge string for table display.
     */
    public static String getLoyaltyBadge(String customerId) {
        return isLoyal(customerId) ? "⭐ Loyal" : "Regular";
    }
}
