package com.example.ne3ma.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.ne3ma.data.model.Donation;
import com.example.ne3ma.data.model.Order;
import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.model.UserRole;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room Database for Ne3ma application.
 */
@Database(entities = {User.class, Donation.class, Order.class}, version = 6, exportSchema = false)
@TypeConverters(Converters.class)
public abstract class Ne3maDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract DonationDao donationDao();
    public abstract OrderDao orderDao();

    private static volatile Ne3maDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static Ne3maDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (Ne3maDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            Ne3maDatabase.class,
                            "ne3ma_database"
                    )
                    .fallbackToDestructiveMigration()
                    .addCallback(sRoomDatabaseCallback)
                    .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Callback to populate the database with mock data.
     * Uses onOpen to ensure data exists even after migrations.
     */
    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);

            databaseWriteExecutor.execute(() -> {
                UserDao userDao = INSTANCE.userDao();

                // Check if beneficiaries already exist
                List<User> existingBeneficiaries = userDao.getAllBeneficiaries();
                if (existingBeneficiaries != null && !existingBeneficiaries.isEmpty()) {
                    // Data already exists, skip population
                    return;
                }

                // Populate with mock beneficiaries for testing
                // Priority: 5 = Very Urgent, 4 = Urgent, 3 = High, 2 = Normal, 1 = Low
                // Each family has a default password

                User beneficiary1 = new User("Family A", UserRole.BENEFICIARY, 36.7538, 3.0588, 4, 5);
                beneficiary1.setNeeds("Family of 4, needs daily meals");
                beneficiary1.setAddress("Rue Didouche Mourad, Alger Centre");
                beneficiary1.setPassword("familyA123");
                userDao.insert(beneficiary1);

                User beneficiary2 = new User("Family B", UserRole.BENEFICIARY, 36.7650, 3.0475, 2, 3);
                beneficiary2.setNeeds("Elderly couple, needs soft food");
                beneficiary2.setAddress("Bab El Oued, Alger");
                beneficiary2.setPassword("familyB123");
                userDao.insert(beneficiary2);

                User beneficiary3 = new User("Family C", UserRole.BENEFICIARY, 36.7420, 3.0700, 5, 4);
                beneficiary3.setNeeds("Single mother with 3 children");
                beneficiary3.setAddress("Hussein Dey, Alger");
                beneficiary3.setPassword("familyC123");
                userDao.insert(beneficiary3);

                User beneficiary4 = new User("Family D", UserRole.BENEFICIARY, 36.7800, 3.0300, 10, 2);
                beneficiary4.setNeeds("Student dormitory, 10 students");
                beneficiary4.setAddress("Ben Aknoun, Alger");
                beneficiary4.setPassword("familyD123");
                userDao.insert(beneficiary4);

                User beneficiary5 = new User("Family E", UserRole.BENEFICIARY, 36.7300, 3.0800, 15, 5);
                beneficiary5.setNeeds("Orphanage, 15 children");
                beneficiary5.setAddress("El Harrach, Alger");
                beneficiary5.setPassword("familyE123");
                userDao.insert(beneficiary5);

                // Mock Donor with password
                User donor = new User("Restaurant Le Bon Pain", UserRole.DONOR, 36.7525, 3.0420, 1, 1);
                donor.setEmail("donor@ne3ma.com");
                donor.setAddress("Place Audin, Alger Centre");
                donor.setPassword("donor123");
                userDao.insert(donor);

                // Mock Driver with password
                User driver = new User("Ahmed Driver", UserRole.DRIVER, 36.7550, 3.0500, 1, 1);
                driver.setEmail("driver@ne3ma.com");
                driver.setPoints(150);
                driver.setPassword("driver123");
                userDao.insert(driver);
            });
        }
    };
}

