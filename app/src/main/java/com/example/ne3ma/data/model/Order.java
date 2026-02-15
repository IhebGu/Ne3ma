package com.example.ne3ma.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.ne3ma.data.local.Converters;

import java.util.UUID;

/**
 * Order entity representing a delivery assignment.
 * Links a donation to a driver and beneficiary.
 */
@Entity(tableName = "orders",
        foreignKeys = {
                @ForeignKey(entity = Donation.class,
                        parentColumns = "id",
                        childColumns = "donationId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = User.class,
                        parentColumns = "id",
                        childColumns = "driverId",
                        onDelete = ForeignKey.SET_NULL),
                @ForeignKey(entity = User.class,
                        parentColumns = "id",
                        childColumns = "beneficiaryId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("donationId"),
                @Index("driverId"),
                @Index("beneficiaryId")
        })
@TypeConverters(Converters.class)
public class Order {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long donationId;
    private Long driverId; // Nullable - assigned when driver accepts
    private long beneficiaryId;

    private OrderStatus status;
    private double distanceKm;
    private int rewardPoints;

    // Quantity allocated to this specific family
    private int allocatedQuantity;

    // QR Code for delivery verification
    private String qrCode;

    // Timestamps
    private long createdAt;
    private long acceptedAt;
    private long deliveredAt;

    public Order() {
        this.createdAt = System.currentTimeMillis();
        this.status = OrderStatus.PENDING;
        this.qrCode = generateQRCode();
    }

    public Order(long donationId, long beneficiaryId, double distanceKm) {
        this();
        this.donationId = donationId;
        this.beneficiaryId = beneficiaryId;
        this.distanceKm = distanceKm;
        this.rewardPoints = calculateRewardPoints(distanceKm);
    }

    /**
     * Generate a unique QR code for this order.
     */
    private String generateQRCode() {
        return "NE3MA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Calculate reward points based on distance.
     * Formula: Points = DistanceInKm * 10
     */
    public static int calculateRewardPoints(double distanceKm) {
        return (int) Math.round(distanceKm * 10);
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getDonationId() { return donationId; }
    public void setDonationId(long donationId) { this.donationId = donationId; }

    public Long getDriverId() { return driverId; }
    public void setDriverId(Long driverId) { this.driverId = driverId; }

    public long getBeneficiaryId() { return beneficiaryId; }
    public void setBeneficiaryId(long beneficiaryId) { this.beneficiaryId = beneficiaryId; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
        this.rewardPoints = calculateRewardPoints(distanceKm);
    }

    public int getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(int rewardPoints) { this.rewardPoints = rewardPoints; }

    public int getAllocatedQuantity() { return allocatedQuantity; }
    public void setAllocatedQuantity(int allocatedQuantity) { this.allocatedQuantity = allocatedQuantity; }

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(long acceptedAt) { this.acceptedAt = acceptedAt; }

    public long getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(long deliveredAt) { this.deliveredAt = deliveredAt; }

    /**
     * Accept the order by a driver.
     */
    public void acceptByDriver(long driverId) {
        this.driverId = driverId;
        this.status = OrderStatus.ACCEPTED;
        this.acceptedAt = System.currentTimeMillis();
    }

    /**
     * Mark the order as delivered.
     */
    public void markAsDelivered() {
        this.status = OrderStatus.DELIVERED;
        this.deliveredAt = System.currentTimeMillis();
    }

    /**
     * Validate QR code for delivery completion.
     */
    public boolean validateQRCode(String scannedCode) {
        return this.qrCode != null && this.qrCode.equals(scannedCode);
    }
}

