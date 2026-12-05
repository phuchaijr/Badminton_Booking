package com.example.badmintongo.network;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "BadmintonGoSession";
    private static final String KEY_TOKEN = "access_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PHONE = "user_phone";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_REMEMBER_ME = "remember_me";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveAuthSession(String token, String name, String email, String role) {
        saveAuthSession(token, null, name, email, null, role);
    }

    public void saveAuthSession(String token, Long userId, String name, String email, String phone, String role) {
        SharedPreferences.Editor editor = prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_ROLE, role);
        if (userId != null) {
            editor.putLong(KEY_USER_ID, userId);
        }
        if (phone != null) {
            editor.putString(KEY_PHONE, phone);
        }
        editor.apply();
    }

    public void updateUserProfile(Long userId, String name, String email, String phone, String role) {
        SharedPreferences.Editor editor = prefs.edit();
        if (userId != null) {
            editor.putLong(KEY_USER_ID, userId);
        }
        if (name != null) {
            editor.putString(KEY_NAME, name);
        }
        if (email != null) {
            editor.putString(KEY_EMAIL, email);
        }
        if (phone != null) {
            editor.putString(KEY_PHONE, phone);
        }
        if (role != null) {
            editor.putString(KEY_ROLE, role);
        }
        editor.apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    public String getUserName() {
        String name = prefs.getString(KEY_NAME, "Người chơi");
        return (name == null || name.trim().isEmpty()) ? "Người chơi" : name;
    }

    public String getUserEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getUserPhone() {
        return prefs.getString(KEY_PHONE, "");
    }

    public String getUserRole() {
        return prefs.getString(KEY_ROLE, "USER");
    }

    public void setRememberMe(boolean remember) {
        prefs.edit().putBoolean(KEY_REMEMBER_ME, remember).apply();
    }

    public boolean isRememberMe() {
        return prefs.getBoolean(KEY_REMEMBER_ME, true);
    }

    public boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
