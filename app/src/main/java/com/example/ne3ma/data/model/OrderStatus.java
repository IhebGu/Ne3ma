package com.example.ne3ma.data.model;

/**
 * Enum representing the status of a donation order.
 */
public enum OrderStatus {
    PENDING,    // Donation created, waiting for driver
    ACCEPTED,   // Driver has accepted the delivery
    IN_TRANSIT, // Driver is on the way
    DELIVERED   // Delivery completed, QR scanned
}

