package com.example.ne3ma.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ne3ma.data.model.Donation;

import java.util.List;

/**
 * Data Access Object for Donation entity.
 */
@Dao
public interface DonationDao {

    @Insert
    long insert(Donation donation);

    @Update
    void update(Donation donation);

    @Delete
    void delete(Donation donation);

    @Query("SELECT * FROM donations WHERE id = :id")
    Donation getDonationById(long id);

    @Query("SELECT * FROM donations WHERE id = :id")
    LiveData<Donation> getDonationByIdLive(long id);

    @Query("SELECT * FROM donations WHERE donorId = :donorId ORDER BY createdAt DESC")
    List<Donation> getDonationsByDonor(long donorId);

    @Query("SELECT * FROM donations WHERE donorId = :donorId ORDER BY createdAt DESC")
    LiveData<List<Donation>> getDonationsByDonorLive(long donorId);

    @Query("SELECT * FROM donations WHERE isAvailable = 1 ORDER BY createdAt DESC")
    List<Donation> getAvailableDonations();

    @Query("SELECT * FROM donations WHERE isAvailable = 1 ORDER BY createdAt DESC")
    LiveData<List<Donation>> getAvailableDonationsLive();

    @Query("UPDATE donations SET isAvailable = 0 WHERE id = :donationId")
    void markAsUnavailable(long donationId);

    @Query("SELECT * FROM donations ORDER BY createdAt DESC")
    List<Donation> getAllDonations();
}

