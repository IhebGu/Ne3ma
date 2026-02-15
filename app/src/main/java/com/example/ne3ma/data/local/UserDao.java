package com.example.ne3ma.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.ne3ma.data.model.User;
import com.example.ne3ma.data.model.UserRole;

import java.util.List;

/**
 * Data Access Object for User entity.
 */
@Dao
public interface UserDao {

    @Insert
    long insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("SELECT * FROM users WHERE id = :id")
    User getUserById(long id);

    @Query("SELECT * FROM users WHERE id = :id")
    LiveData<User> getUserByIdLive(long id);

    @Query("SELECT * FROM users WHERE role = :role")
    List<User> getUsersByRole(UserRole role);

    @Query("SELECT * FROM users WHERE role = :role")
    LiveData<List<User>> getUsersByRoleLive(UserRole role);

    @Query("SELECT * FROM users WHERE role = 'BENEFICIARY'")
    List<User> getAllBeneficiaries();

    @Query("SELECT * FROM users WHERE role = 'BENEFICIARY' ORDER BY priority DESC")
    List<User> getAllBeneficiariesByPriority();

    @Query("SELECT * FROM users WHERE name = :name AND role = :role LIMIT 1")
    User getUserByNameAndRole(String name, UserRole role);

    @Query("SELECT * FROM users WHERE name = :name AND password = :password AND role = :role LIMIT 1")
    User authenticate(String name, String password, UserRole role);

    @Query("SELECT * FROM users WHERE name = :name AND role = :role LIMIT 1")
    User checkUserExists(String name, UserRole role);

    @Query("SELECT * FROM users WHERE name = :name LIMIT 1")
    User getUserByName(String name);

    @Query("SELECT * FROM users WHERE name = :name AND password = :password LIMIT 1")
    User authenticateByNameAndPassword(String name, String password);

    @Query("SELECT * FROM users")
    List<User> getAllUsers();

    @Query("UPDATE users SET points = points + :points WHERE id = :userId")
    void addPoints(long userId, int points);

    @Query("SELECT points FROM users WHERE id = :userId")
    int getPoints(long userId);
}

