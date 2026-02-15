package com.example.ne3ma.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.ne3ma.data.model.UserRole;

/**
 * Utility class for session management.
 * Stores current user information.
 */
public class SessionManager {

    private static final String PREF_NAME = "Ne3maSession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_LATITUDE = "latitude";
    private static final String KEY_LONGITUDE = "longitude";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Create a user session.
     */
    public void createSession(long userId, String userName, UserRole role) {
        editor.putLong(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, userName);
        editor.putString(KEY_USER_ROLE, role.name());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Check if user is logged in.
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get current user ID.
     */
    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1);
    }

    /**
     * Get current user name.
     */
    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    /**
     * Get current user role.
     */
    public UserRole getUserRole() {
        String roleStr = prefs.getString(KEY_USER_ROLE, null);
        if (roleStr != null) {
            return UserRole.valueOf(roleStr);
        }
        return null;
    }

    /**
     * Save user's current location.
     */
    public void saveLocation(double latitude, double longitude) {
        editor.putLong(KEY_LATITUDE, Double.doubleToRawLongBits(latitude));
        editor.putLong(KEY_LONGITUDE, Double.doubleToRawLongBits(longitude));
        editor.apply();
    }

    /**
     * Get user's latitude.
     */
    public double getLatitude() {
        return Double.longBitsToDouble(prefs.getLong(KEY_LATITUDE, Double.doubleToRawLongBits(0)));
    }

    /**
     * Get user's longitude.
     */
    public double getLongitude() {
        return Double.longBitsToDouble(prefs.getLong(KEY_LONGITUDE, Double.doubleToRawLongBits(0)));
    }

    /**
     * Clear session (logout).
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}

