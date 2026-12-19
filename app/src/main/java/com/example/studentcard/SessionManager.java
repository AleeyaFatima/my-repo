package com.example.studentcard;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper class managing SharedPreferences for login session, Remember Me,
 * theme settings, and persisted student contact details.
 */
public class SessionManager {

    private static final String PREF_NAME = "portal_prefs";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_SAVED_USERNAME = "saved_username";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_PHONE = "student_phone";
    private static final String KEY_EMERGENCY_PHONE = "student_emergency_phone";
    private static final String KEY_LAST_SYNC = "last_sync_time";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveLoginSession(String username, boolean rememberMe) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putBoolean(KEY_REMEMBER_ME, rememberMe);
        if (rememberMe) {
            editor.putString(KEY_SAVED_USERNAME, username);
        } else {
            editor.remove(KEY_SAVED_USERNAME);
        }
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean isRememberMeEnabled() {
        return prefs.getBoolean(KEY_REMEMBER_ME, false);
    }

    public String getSavedUsername() {
        return prefs.getString(KEY_SAVED_USERNAME, "");
    }

    public void clearSession() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        if (!isRememberMeEnabled()) {
            editor.remove(KEY_SAVED_USERNAME);
        }
        editor.apply();
    }

    public void saveContactInfo(String phone, String emergencyPhone) {
        prefs.edit()
                .putString(KEY_PHONE, phone)
                .putString(KEY_EMERGENCY_PHONE, emergencyPhone)
                .apply();
    }

    public String getPhone(String fallback) {
        return prefs.getString(KEY_PHONE, fallback);
    }

    public String getEmergencyPhone(String fallback) {
        return prefs.getString(KEY_EMERGENCY_PHONE, fallback);
    }

    public boolean isDarkModeEnabled() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }

    public void saveLastSyncTime(String timestamp) {
        prefs.edit().putString(KEY_LAST_SYNC, timestamp).apply();
    }

    public String getLastSyncTime() {
        return prefs.getString(KEY_LAST_SYNC, "Never synced");
    }
}
