package com.example.ne3ma.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Donation entity representing food items donated.
 */
@Entity(tableName = "donations",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "donorId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("donorId")})
public class Donation {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long donorId;
    private String photoUri;
    private String description;
    private int quantity;
    private String unit; // e.g., "Baguettes", "Meals", "Kg"
    private long expiryDate;
    private boolean isAvailable;

    // Donor's location at time of donation
    private double pickupLatitude;
    private double pickupLongitude;

    // Timestamps
    private long createdAt;
    private long updatedAt;

    public Donation() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isAvailable = true;
    }

    public Donation(long donorId, String description, int quantity, String unit) {
        this();
        this.donorId = donorId;
        this.description = description;
        this.quantity = quantity;
        this.unit = unit;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getDonorId() { return donorId; }
    public void setDonorId(long donorId) { this.donorId = donorId; }

    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public long getExpiryDate() { return expiryDate; }
    public void setExpiryDate(long expiryDate) { this.expiryDate = expiryDate; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public double getPickupLatitude() { return pickupLatitude; }
    public void setPickupLatitude(double pickupLatitude) { this.pickupLatitude = pickupLatitude; }

    public double getPickupLongitude() { return pickupLongitude; }
    public void setPickupLongitude(double pickupLongitude) { this.pickupLongitude = pickupLongitude; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Calculate how many beneficiaries this donation can help.
     * Logic: 1 unit = 1 beneficiary/family
     */
    public int calculateBeneficiaries() {
        return quantity;
    }

    /**
     * Get a formatted string showing impact.
     */
    public String getImpactMessage() {
        int beneficiaries = calculateBeneficiaries();
        if (beneficiaries == 1) {
            return "This donation will help 1 family.";
        }
        return "This donation will help " + beneficiaries + " families.";
    }
}

