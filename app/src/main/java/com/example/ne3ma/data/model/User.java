package com.example.ne3ma.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.example.ne3ma.data.local.Converters;

/**
 * User entity representing donors, drivers, and beneficiaries.
 * Privacy Note: For beneficiaries, the detailed address is never exposed in UI.
 */
@Entity(tableName = "users")
@TypeConverters(Converters.class)
public class User {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private String email;
    private String phone;
    private String password;
    private UserRole role;
    private int points;
    private double latitude;
    private double longitude;

    // For beneficiaries: their needs description (kept private)
    private String needs;

    // For beneficiaries: family size (number of members)
    private int familySize;

    // For beneficiaries: priority level (higher = more urgent, default = 1)
    private int priority;

    // Address for Google Maps distance calculation
    private String address;

    // Timestamps
    private long createdAt;
    private long updatedAt;

    public User() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.points = 0;
        this.familySize = 1; // Default family size
        this.priority = 1;   // Default priority (1 = normal, higher = more urgent)
    }

    public User(String name, UserRole role, double latitude, double longitude) {
        this();
        this.name = name;
        this.role = role;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public User(String name, UserRole role, double latitude, double longitude, int familySize, int priority) {
        this(name, role, latitude, longitude);
        this.familySize = familySize;
        this.priority = priority;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public String getNeeds() { return needs; }
    public void setNeeds(String needs) { this.needs = needs; }

    public int getFamilySize() { return familySize; }
    public void setFamilySize(int familySize) { this.familySize = familySize; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Add points to the user's account (for drivers).
     */
    public void addPoints(int pointsToAdd) {
        this.points += pointsToAdd;
        this.updatedAt = System.currentTimeMillis();
    }
}

