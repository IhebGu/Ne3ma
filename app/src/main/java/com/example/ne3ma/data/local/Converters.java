package com.example.ne3ma.data.local;

import androidx.room.TypeConverter;

import com.example.ne3ma.data.model.OrderStatus;
import com.example.ne3ma.data.model.UserRole;

/**
 * Type converters for Room database.
 */
public class Converters {

    @TypeConverter
    public static String fromUserRole(UserRole role) {
        return role == null ? null : role.name();
    }

    @TypeConverter
    public static UserRole toUserRole(String value) {
        return value == null ? null : UserRole.valueOf(value);
    }

    @TypeConverter
    public static String fromOrderStatus(OrderStatus status) {
        return status == null ? null : status.name();
    }

    @TypeConverter
    public static OrderStatus toOrderStatus(String value) {
        return value == null ? null : OrderStatus.valueOf(value);
    }
}

