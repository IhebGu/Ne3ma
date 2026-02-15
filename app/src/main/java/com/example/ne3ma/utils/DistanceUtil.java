package com.example.ne3ma.utils;

/**
 * Utility class for distance calculations using the Haversine formula.
 * Used to calculate distances between donors, drivers, and beneficiaries.
 */
public class DistanceUtil {

    // Earth's radius in kilometers
    private static final double EARTH_RADIUS_KM = 6371.0;

    // Points multiplier per kilometer
    private static final int POINTS_PER_KM = 10;

    /**
     * Calculate the distance between two geographic coordinates using the Haversine formula.
     *
     * @param lat1 Latitude of point 1
     * @param lon1 Longitude of point 1
     * @param lat2 Latitude of point 2
     * @param lon2 Longitude of point 2
     * @return Distance in kilometers
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // Convert degrees to radians
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);

        // Haversine formula
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Calculate the total distance for a delivery (donor -> driver -> beneficiary).
     *
     * @param donorLat Donor latitude
     * @param donorLon Donor longitude
     * @param driverLat Driver latitude (current position)
     * @param driverLon Driver longitude
     * @param beneficiaryLat Beneficiary latitude
     * @param beneficiaryLon Beneficiary longitude
     * @return Total distance in kilometers
     */
    public static double calculateTotalDeliveryDistance(
            double donorLat, double donorLon,
            double driverLat, double driverLon,
            double beneficiaryLat, double beneficiaryLon) {

        // Distance from driver to donor (pickup)
        double pickupDistance = calculateDistance(driverLat, driverLon, donorLat, donorLon);

        // Distance from donor to beneficiary (delivery)
        double deliveryDistance = calculateDistance(donorLat, donorLon, beneficiaryLat, beneficiaryLon);

        return pickupDistance + deliveryDistance;
    }

    /**
     * Calculate reward points based on distance.
     * Formula: Points = DistanceInKm * 10
     *
     * @param distanceKm Distance in kilometers
     * @return Points to reward
     */
    public static int calculatePoints(double distanceKm) {
        return (int) Math.round(distanceKm * POINTS_PER_KM);
    }

    /**
     * Calculate points and return a formatted display string.
     *
     * @param distanceKm Distance in kilometers
     * @return Formatted string like "25 points"
     */
    public static String getPointsDisplay(double distanceKm) {
        int points = calculatePoints(distanceKm);
        return points + " points";
    }

    /**
     * Format distance for display.
     *
     * @param distanceKm Distance in kilometers
     * @return Formatted string like "2.5 km"
     */
    public static String formatDistance(double distanceKm) {
        if (distanceKm < 1) {
            int meters = (int) (distanceKm * 1000);
            return meters + " m";
        }
        return String.format("%.1f km", distanceKm);
    }

    /**
     * Estimate delivery time based on distance.
     * Assumes average speed of 30 km/h in urban areas.
     *
     * @param distanceKm Distance in kilometers
     * @return Estimated time in minutes
     */
    public static int estimateDeliveryTime(double distanceKm) {
        double averageSpeedKmPerHour = 30.0;
        double timeHours = distanceKm / averageSpeedKmPerHour;
        return (int) Math.ceil(timeHours * 60); // Convert to minutes
    }

    /**
     * Get formatted estimated time.
     *
     * @param distanceKm Distance in kilometers
     * @return Formatted string like "15 min"
     */
    public static String getEstimatedTimeDisplay(double distanceKm) {
        int minutes = estimateDeliveryTime(distanceKm);
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;
        return String.format("%dh %02dmin", hours, remainingMinutes);
    }
}

