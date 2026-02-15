package com.example.ne3ma.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ne3ma.data.model.Order;
import com.example.ne3ma.data.model.OrderStatus;

import java.util.List;

/**
 * Data Access Object for Order entity.
 */
@Dao
public interface OrderDao {

    @Insert
    long insert(Order order);

    @Update
    void update(Order order);

    @Delete
    void delete(Order order);

    @Query("SELECT * FROM orders WHERE id = :id")
    Order getOrderById(long id);

    @Query("SELECT * FROM orders WHERE id = :id")
    LiveData<Order> getOrderByIdLive(long id);

    @Query("SELECT * FROM orders WHERE qrCode = :qrCode")
    Order getOrderByQRCode(String qrCode);

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY createdAt DESC")
    List<Order> getOrdersByStatus(OrderStatus status);

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY distanceKm ASC")
    LiveData<List<Order>> getOrdersByStatusSortedByDistance(OrderStatus status);

    @Query("SELECT * FROM orders WHERE status = 'PENDING' ORDER BY distanceKm ASC")
    List<Order> getPendingOrdersSortedByDistance();

    @Query("SELECT * FROM orders WHERE status = 'PENDING' ORDER BY distanceKm ASC")
    LiveData<List<Order>> getPendingOrdersSortedByDistanceLive();

    @Query("SELECT * FROM orders WHERE driverId = :driverId ORDER BY createdAt DESC")
    List<Order> getOrdersByDriver(long driverId);

    @Query("SELECT * FROM orders WHERE driverId = :driverId ORDER BY createdAt DESC")
    LiveData<List<Order>> getOrdersByDriverLive(long driverId);

    @Query("SELECT * FROM orders WHERE beneficiaryId = :beneficiaryId ORDER BY createdAt DESC")
    List<Order> getOrdersByBeneficiary(long beneficiaryId);

    @Query("SELECT * FROM orders WHERE beneficiaryId = :beneficiaryId ORDER BY createdAt DESC")
    LiveData<List<Order>> getOrdersByBeneficiaryLive(long beneficiaryId);

    @Query("SELECT * FROM orders WHERE beneficiaryId = :beneficiaryId AND driverId = :driverId ORDER BY createdAt DESC")
    List<Order> getOrdersByBeneficiaryAndDriver(long beneficiaryId, long driverId);

    @Query("UPDATE orders SET status = :status, driverId = :driverId, acceptedAt = :acceptedAt WHERE id = :orderId")
    void acceptOrder(long orderId, long driverId, OrderStatus status, long acceptedAt);

    @Query("UPDATE orders SET status = 'DELIVERED', deliveredAt = :deliveredAt WHERE id = :orderId")
    void markAsDelivered(long orderId, long deliveredAt);

    @Query("SELECT * FROM orders WHERE donationId = :donationId")
    Order getOrderByDonationId(long donationId);
}

