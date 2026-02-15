package com.example.ne3ma.utils;

/**
 * Utility class for donation-related calculations.
 */
public class DonationUtil {

    /**
     * Calculate the number of beneficiaries that can be helped.
     * Logic: 1 beneficiary = 1 unit
     *
     * @param quantity The quantity of food items
     * @return Number of beneficiaries
     */
    public static int calculateBeneficiaries(int quantity) {
        return quantity;
    }

    /**
     * Get impact message for a donation.
     *
     * @param quantity The quantity of food items
     * @return Formatted impact message
     */
    public static String getImpactMessage(int quantity) {
        int beneficiaries = calculateBeneficiaries(quantity);
        if (beneficiaries == 0) {
            return "Please enter a quantity.";
        } else if (beneficiaries == 1) {
            return "🌟 This donation will help 1 family!";
        } else {
            return "🌟 This donation will help " + beneficiaries + " families!";
        }
    }

    /**
     * Get a short summary of the donation.
     *
     * @param quantity Quantity
     * @param unit Unit type
     * @return Summary string like "50 Baguettes"
     */
    public static String getDonationSummary(int quantity, String unit) {
        return quantity + " " + unit;
    }

    /**
     * Validate donation input.
     *
     * @param quantity Quantity to validate
     * @return true if valid
     */
    public static boolean isValidQuantity(int quantity) {
        return quantity > 0;
    }

    /**
     * Validate unit input.
     *
     * @param unit Unit to validate
     * @return true if valid
     */
    public static boolean isValidUnit(String unit) {
        return unit != null && !unit.trim().isEmpty();
    }

    /**
     * Common food unit types.
     */
    public static final String[] COMMON_UNITS = {
            "Meals",
            "Baguettes",
            "Kg",
            "Portions",
            "Boxes",
            "Plates",
            "Sandwiches",
            "Bottles",
            "Cans",
            "Packages"
    };
}

