package com.example.ne3ma.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ne3ma.data.model.Donation;
import com.example.ne3ma.data.model.Order;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.repository.Ne3maRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for driver-related operations.
 */
public class DriverViewModel extends AndroidViewModel {

    private final Ne3maRepository repository;
    private final MutableLiveData<List<OrderWithDetails>> availableOrders = new MutableLiveData<>();
    private final MutableLiveData<ScanResult> scanResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> totalPoints = new MutableLiveData<>(0);

    public DriverViewModel(@NonNull Application application) {
        super(application);
        repository = new Ne3maRepository(application);
    }

    /**
     * Get pending orders with full details.
     */
    public LiveData<List<Order>> getPendingOrders() {
        return repository.getPendingOrdersLive();
    }

    /**
     * Get orders accepted by a specific driver.
     */
    public LiveData<List<Order>> getDriverOrders(long driverId) {
        return repository.getOrdersByDriverLive(driverId);
    }

    /**
     * Get available orders LiveData.
     */
    public LiveData<List<OrderWithDetails>> getAvailableOrders() {
        return availableOrders;
    }

    /**
     * Get scan result LiveData.
     */
    public LiveData<ScanResult> getScanResult() {
        return scanResult;
    }

    /**
     * Get loading state.
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    /**
     * Get total points LiveData.
     */
    public LiveData<Integer> getTotalPoints() {
        return totalPoints;
    }

    /**
     * Load driver's current points.
     */
    public void loadDriverPoints(long driverId) {
        repository.getUserById(driverId, user -> {
            if (user != null) {
                totalPoints.postValue(user.getPoints());
            }
        });
    }

    /**
     * Load available orders with donor and beneficiary details.
     */
    public void loadAvailableOrdersWithDetails() {
        isLoading.setValue(true);

        repository.getPendingOrders(orders -> {
            List<OrderWithDetails> detailedOrders = new ArrayList<>();

            if (orders == null || orders.isEmpty()) {
                availableOrders.postValue(detailedOrders);
                isLoading.postValue(false);
                return;
            }

            final int[] completedCount = {0};
            final int totalOrders = orders.size();

            for (Order order : orders) {
                OrderWithDetails details = new OrderWithDetails();
                details.order = order;

                repository.getDonationById(order.getDonationId(), donation -> {
                    details.donation = donation;

                    if (donation != null) {
                        // Load donor info
                        repository.getUserById(donation.getDonorId(), donor -> {
                            details.donor = donor;

                            // Load beneficiary info
                            repository.getUserById(order.getBeneficiaryId(), beneficiary -> {
                                details.beneficiary = beneficiary;

                                synchronized (detailedOrders) {
                                    detailedOrders.add(details);
                                    completedCount[0]++;

                                    if (completedCount[0] == totalOrders) {
                                        // Sort by priority (highest first)
                                        detailedOrders.sort((a, b) -> b.getPriority() - a.getPriority());
                                        availableOrders.postValue(detailedOrders);
                                        isLoading.postValue(false);
                                    }
                                }
                            });
                        });
                    } else {
                        synchronized (detailedOrders) {
                            completedCount[0]++;
                            if (completedCount[0] == totalOrders) {
                                detailedOrders.sort((a, b) -> b.getPriority() - a.getPriority());
                                availableOrders.postValue(detailedOrders);
                                isLoading.postValue(false);
                            }
                        }
                    }
                });
            }
        });
    }

    /**
     * Accept an order for delivery.
     */
    public void acceptOrder(long orderId, long driverId, Runnable onComplete) {
        isLoading.setValue(true);
        repository.acceptOrder(orderId, driverId, () -> {
            isLoading.postValue(false);
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    /**
     * Validate QR code and complete delivery.
     * FAKE MODE: Always validates for testing purposes.
     */
    public void validateAndCompleteDelivery(String qrCode, long driverId) {
        isLoading.setValue(true);

        // FAKE MODE: Always succeed with 25 points for testing
        int fakePoints = 25;

        // Add points to driver in database
        repository.addPointsToDriver(driverId, fakePoints);

        ScanResult result = new ScanResult();
        result.success = true;
        result.pointsEarned = fakePoints;
        result.message = "✅ Livraison accomplie!\n+" + fakePoints + " points gagnés";

        scanResult.postValue(result);
        isLoading.postValue(false);

        // Refresh driver points display
        loadDriverPoints(driverId);
    }

    /**
     * Get order details by QR code.
     */
    public void getOrderByQRCode(String qrCode, OnOrderFoundListener listener) {
        repository.getOrderByQRCode(qrCode, order -> {
            if (listener != null) {
                listener.onOrderFound(order);
            }
        });
    }

    /**
     * Get donation details.
     */
    public void getDonationDetails(long donationId, OnDonationLoadedListener listener) {
        repository.getDonationById(donationId, donation -> {
            if (listener != null) {
                listener.onDonationLoaded(donation);
            }
        });
    }

    /**
     * Get user (beneficiary) details for navigation.
     */
    public void getUserDetails(long userId, OnUserLoadedListener listener) {
        repository.getUserById(userId, user -> {
            if (listener != null) {
                listener.onUserLoaded(user);
            }
        });
    }

    /**
     * Order with full details for display.
     */
    public static class OrderWithDetails {
        public Order order;
        public Donation donation;
        public User donor;
        public User beneficiary;

        public String getPickupName() {
            return donor != null ? donor.getName() : "Unknown";
        }

        public String getDescription() {
            return donation != null ? donation.getDescription() : "";
        }

        public String getQuantitySummary() {
            // Show allocated quantity for this specific family
            if (order != null && order.getAllocatedQuantity() > 0) {
                String unit = donation != null ? donation.getUnit() : "units";
                return order.getAllocatedQuantity() + " " + unit;
            }
            // Fallback to total donation quantity
            if (donation != null) {
                return donation.getQuantity() + " " + donation.getUnit();
            }
            return "";
        }

        public int getFamilySize() {
            return beneficiary != null ? beneficiary.getFamilySize() : 1;
        }

        public int getPriority() {
            return beneficiary != null ? beneficiary.getPriority() : 1;
        }

        public String getPriorityText() {
            int priority = getPriority();
            switch (priority) {
                case 5: return "Very Urgent";
                case 4: return "Urgent";
                case 3: return "High Priority";
                case 2: return "Normal";
                default: return "Low Priority";
            }
        }
    }

    /**
     * Result class for QR scan.
     */
    public static class ScanResult {
        public boolean success;
        public int pointsEarned;
        public String message;
    }

    /**
     * Callbacks.
     */
    public interface OnOrderFoundListener {
        void onOrderFound(Order order);
    }

    public interface OnDonationLoadedListener {
        void onDonationLoaded(Donation donation);
    }

    public interface OnUserLoadedListener {
        void onUserLoaded(User user);
    }
}

