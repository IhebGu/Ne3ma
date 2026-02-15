package com.example.ne3ma.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.ne3ma.data.local.DonationDao;
import com.example.ne3ma.data.local.Ne3maDatabase;
import com.example.ne3ma.data.local.OrderDao;
import com.example.ne3ma.data.local.UserDao;
import com.example.ne3ma.data.model.Donation;
import com.example.ne3ma.data.model.Order;
import com.example.ne3ma.data.model.OrderStatus;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.model.UserRole;
import com.example.ne3ma.utils.DistanceUtil;

import java.util.List;

/**
 * Repository class that acts as a single source of truth for all data operations.
 */
public class Ne3maRepository {

    private final UserDao userDao;
    private final DonationDao donationDao;
    private final OrderDao orderDao;

    public Ne3maRepository(Application application) {
        Ne3maDatabase db = Ne3maDatabase.getDatabase(application);
        userDao = db.userDao();
        donationDao = db.donationDao();
        orderDao = db.orderDao();
    }

    // ==================== USER OPERATIONS ====================

    public void insertUser(User user, OnUserInsertedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            long id = userDao.insert(user);
            if (callback != null) {
                callback.onUserInserted(id);
            }
        });
    }

    public void updateUser(User user) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> userDao.update(user));
    }

    public void getUserById(long id, OnUserLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            User user = userDao.getUserById(id);
            if (callback != null) {
                callback.onUserLoaded(user);
            }
        });
    }

    public LiveData<User> getUserByIdLive(long id) {
        return userDao.getUserByIdLive(id);
    }

    public void getUsersByRole(UserRole role, OnUsersLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            List<User> users = userDao.getUsersByRole(role);
            if (callback != null) {
                callback.onUsersLoaded(users);
            }
        });
    }

    public void getAllBeneficiaries(OnUsersLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            List<User> beneficiaries = userDao.getAllBeneficiaries();
            if (callback != null) {
                callback.onUsersLoaded(beneficiaries);
            }
        });
    }

    public void addPointsToUser(long userId, int points) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> userDao.addPoints(userId, points));
    }

    // ==================== DONATION OPERATIONS ====================

    public void insertDonation(Donation donation, OnDonationInsertedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            long id = donationDao.insert(donation);
            if (callback != null) {
                callback.onDonationInserted(id);
            }
        });
    }

    public void updateDonation(Donation donation) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> donationDao.update(donation));
    }

    public void getDonationById(long id, OnDonationLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            Donation donation = donationDao.getDonationById(id);
            if (callback != null) {
                callback.onDonationLoaded(donation);
            }
        });
    }

    public LiveData<List<Donation>> getAvailableDonationsLive() {
        return donationDao.getAvailableDonationsLive();
    }

    public LiveData<List<Donation>> getDonationsByDonorLive(long donorId) {
        return donationDao.getDonationsByDonorLive(donorId);
    }

    public void markDonationAsUnavailable(long donationId) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> donationDao.markAsUnavailable(donationId));
    }

    // ==================== ORDER OPERATIONS ====================

    public void insertOrder(Order order, OnOrderInsertedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            long id = orderDao.insert(order);
            if (callback != null) {
                callback.onOrderInserted(id);
            }
        });
    }

    public void updateOrder(Order order) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> orderDao.update(order));
    }

    public void getOrderById(long id, OnOrderLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            Order order = orderDao.getOrderById(id);
            if (callback != null) {
                callback.onOrderLoaded(order);
            }
        });
    }

    public LiveData<Order> getOrderByIdLive(long id) {
        return orderDao.getOrderByIdLive(id);
    }

    public LiveData<List<Order>> getPendingOrdersLive() {
        return orderDao.getPendingOrdersSortedByDistanceLive();
    }

    public void getPendingOrders(OnOrdersLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            List<Order> orders = orderDao.getPendingOrdersSortedByDistance();
            if (callback != null) {
                callback.onOrdersLoaded(orders);
            }
        });
    }

    public LiveData<List<Order>> getOrdersByDriverLive(long driverId) {
        return orderDao.getOrdersByDriverLive(driverId);
    }

    public LiveData<List<Order>> getOrdersByBeneficiaryLive(long beneficiaryId) {
        return orderDao.getOrdersByBeneficiaryLive(beneficiaryId);
    }

    public void acceptOrder(long orderId, long driverId, Runnable onComplete) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            orderDao.acceptOrder(orderId, driverId, OrderStatus.ACCEPTED, System.currentTimeMillis());
            if (onComplete != null) {
                onComplete.run();
            }
        });
    }

    /**
     * Add points to a driver (for fake/test mode).
     */
    public void addPointsToDriver(long driverId, int points) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            userDao.addPoints(driverId, points);
        });
    }

    public void completeOrderByQRCode(String qrCode, long driverId, OnOrderCompletedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            Order order = null;

            // First try to find by order QR code
            order = orderDao.getOrderByQRCode(qrCode);

            // If not found, check if it's a beneficiary QR code format
            if (order == null && qrCode != null && qrCode.startsWith("NE3MA-BENEFICIARY-")) {
                try {
                    String beneficiaryIdStr = qrCode.replace("NE3MA-BENEFICIARY-", "");
                    long beneficiaryId = Long.parseLong(beneficiaryIdStr);

                    // Find an accepted order for this beneficiary assigned to this driver
                    List<Order> orders = orderDao.getOrdersByBeneficiaryAndDriver(beneficiaryId, driverId);
                    if (orders != null && !orders.isEmpty()) {
                        for (Order o : orders) {
                            if (o.getStatus() == OrderStatus.ACCEPTED) {
                                order = o;
                                break;
                            }
                        }
                    }
                } catch (NumberFormatException e) {
                    // Invalid beneficiary ID format
                }
            }

            if (order == null) {
                // QR code not found
                if (callback != null) {
                    callback.onOrderCompleted(false, 0, "❌ Code QR invalide.\nCe code n'existe pas dans le système.");
                }
                return;
            }

            if (order.getDriverId() == null) {
                // Order not accepted by any driver
                if (callback != null) {
                    callback.onOrderCompleted(false, 0, "❌ Cette commande n'a pas encore été acceptée.\nVeuillez d'abord accepter la livraison.");
                }
                return;
            }

            if (order.getDriverId() != driverId) {
                // Order accepted by another driver
                if (callback != null) {
                    callback.onOrderCompleted(false, 0, "❌ Cette commande est assignée à un autre chauffeur.\nVous ne pouvez pas la compléter.");
                }
                return;
            }

            if (order.getStatus() == OrderStatus.DELIVERED) {
                // Order already delivered
                if (callback != null) {
                    callback.onOrderCompleted(false, 0, "⚠️ Cette commande a déjà été livrée.");
                }
                return;
            }

            // All checks passed - complete the delivery
            orderDao.markAsDelivered(order.getId(), System.currentTimeMillis());
            userDao.addPoints(driverId, order.getRewardPoints());

            if (callback != null) {
                callback.onOrderCompleted(true, order.getRewardPoints(), null);
            }
        });
    }

    public void getOrderByQRCode(String qrCode, OnOrderLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            Order order = orderDao.getOrderByQRCode(qrCode);
            if (callback != null) {
                callback.onOrderLoaded(order);
            }
        });
    }

    // ==================== MATCHING LOGIC ====================

    /**
     * Find the highest priority beneficiary for a donor location.
     * Uses priority first, then distance for tie-breaking.
     * Privacy: Only returns distance, not detailed address.
     */
    public void findNearestBeneficiary(double donorLat, double donorLon, OnBeneficiaryMatchCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            // Get beneficiaries sorted by priority (highest first)
            List<User> beneficiaries = userDao.getAllBeneficiariesByPriority();

            User bestMatch = null;
            double matchDistance = Double.MAX_VALUE;

            // Find the highest priority beneficiary that needs food
            // If multiple have same priority, choose the nearest one
            int highestPriority = 0;

            for (User beneficiary : beneficiaries) {
                double distance = DistanceUtil.calculateDistance(
                        donorLat, donorLon,
                        beneficiary.getLatitude(), beneficiary.getLongitude()
                );

                // Select if higher priority, or same priority but closer
                if (beneficiary.getPriority() > highestPriority ||
                    (beneficiary.getPriority() == highestPriority && distance < matchDistance)) {
                    highestPriority = beneficiary.getPriority();
                    matchDistance = distance;
                    bestMatch = beneficiary;
                }
            }

            if (callback != null) {
                callback.onBeneficiaryFound(bestMatch, matchDistance);
            }
        });
    }

    /**
     * Create a donation with automatic beneficiary matching based on priority.
     * Serves highest priority families first.
     */
    public void createDonationWithMatching(Donation donation, OnDonationCreatedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            // Insert donation
            long donationId = donationDao.insert(donation);

            // Find highest priority beneficiary
            List<User> beneficiaries = userDao.getAllBeneficiariesByPriority();

            User bestMatch = null;
            double matchDistance = Double.MAX_VALUE;
            int highestPriority = 0;

            for (User beneficiary : beneficiaries) {
                double distance = DistanceUtil.calculateDistance(
                        donation.getPickupLatitude(), donation.getPickupLongitude(),
                        beneficiary.getLatitude(), beneficiary.getLongitude()
                );

                // Select if higher priority, or same priority but closer
                if (beneficiary.getPriority() > highestPriority ||
                    (beneficiary.getPriority() == highestPriority && distance < matchDistance)) {
                    highestPriority = beneficiary.getPriority();
                    matchDistance = distance;
                    bestMatch = beneficiary;
                }
            }

            if (bestMatch != null) {
                // Create order with calculated distance
                Order order = new Order(donationId, bestMatch.getId(), matchDistance);
                long orderId = orderDao.insert(order);

                if (callback != null) {
                    callback.onDonationCreated(donationId, orderId, matchDistance, order.getRewardPoints());
                }
            } else {
                if (callback != null) {
                    callback.onDonationCreated(donationId, -1, 0, 0);
                }
            }
        });
    }

    /**
     * Get all beneficiaries sorted by priority.
     */
    public void getAllBeneficiariesByPriority(OnUsersLoadedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            List<User> beneficiaries = userDao.getAllBeneficiariesByPriority();
            if (callback != null) {
                callback.onUsersLoaded(beneficiaries);
            }
        });
    }

    /**
     * Calculate total delivery points from donor location to all beneficiaries.
     */
    public void calculateTotalDeliveryPoints(double donorLat, double donorLon, OnTotalPointsCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            List<User> beneficiaries = userDao.getAllBeneficiariesByPriority();
            double totalDistance = 0;

            for (User beneficiary : beneficiaries) {
                totalDistance += DistanceUtil.calculateDistance(
                        donorLat, donorLon,
                        beneficiary.getLatitude(), beneficiary.getLongitude()
                );
            }

            int totalPoints = DistanceUtil.calculatePoints(totalDistance);

            if (callback != null) {
                callback.onTotalPointsCalculated(totalPoints, totalDistance);
            }
        });
    }

    /**
     * Create a donation and distribute to multiple families based on quantity and priority.
     * Creates multiple orders - one for each family that receives food.
     */
    public void createDonationWithMultipleOrders(Donation donation, OnMultipleOrdersCreatedCallback callback) {
        Ne3maDatabase.databaseWriteExecutor.execute(() -> {
            // Insert donation
            long donationId = donationDao.insert(donation);

            // Get beneficiaries sorted by priority
            List<User> beneficiaries = userDao.getAllBeneficiariesByPriority();

            int remainingQuantity = donation.getQuantity();
            int totalPoints = 0;
            int orderCount = 0;

            // Distribute food to families by priority
            for (User beneficiary : beneficiaries) {
                if (remainingQuantity <= 0) break;

                int familySize = beneficiary.getFamilySize();
                int allocation = Math.min(familySize, remainingQuantity);

                if (allocation > 0) {
                    // Calculate distance for this delivery
                    double distance = DistanceUtil.calculateDistance(
                            donation.getPickupLatitude(), donation.getPickupLongitude(),
                            beneficiary.getLatitude(), beneficiary.getLongitude()
                    );

                    // Create order for this family
                    Order order = new Order(donationId, beneficiary.getId(), distance);
                    order.setAllocatedQuantity(allocation);
                    orderDao.insert(order);

                    totalPoints += order.getRewardPoints();
                    orderCount++;
                    remainingQuantity -= allocation;
                }
            }

            if (callback != null) {
                callback.onOrdersCreated(donationId, orderCount, totalPoints);
            }
        });
    }

    // ==================== CALLBACKS ====================

    public interface OnUserInsertedCallback {
        void onUserInserted(long userId);
    }

    public interface OnUserLoadedCallback {
        void onUserLoaded(User user);
    }

    public interface OnUsersLoadedCallback {
        void onUsersLoaded(List<User> users);
    }

    public interface OnDonationInsertedCallback {
        void onDonationInserted(long donationId);
    }

    public interface OnDonationLoadedCallback {
        void onDonationLoaded(Donation donation);
    }

    public interface OnOrderInsertedCallback {
        void onOrderInserted(long orderId);
    }

    public interface OnOrderLoadedCallback {
        void onOrderLoaded(Order order);
    }

    public interface OnOrdersLoadedCallback {
        void onOrdersLoaded(List<Order> orders);
    }

    public interface OnBeneficiaryMatchCallback {
        void onBeneficiaryFound(User beneficiary, double distanceKm);
    }

    public interface OnDonationCreatedCallback {
        void onDonationCreated(long donationId, long orderId, double distanceKm, int points);
    }

    public interface OnOrderCompletedCallback {
        void onOrderCompleted(boolean success, int pointsEarned, String errorMessage);
    }

    public interface OnTotalPointsCallback {
        void onTotalPointsCalculated(int totalPoints, double totalDistance);
    }

    public interface OnMultipleOrdersCreatedCallback {
        void onOrdersCreated(long donationId, int orderCount, int totalPoints);
    }
}

