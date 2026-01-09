package com.example.datereminder.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefsHelper {
    private static final String PREFS_NAME = "DateReminderPrefs";
    private static final String KEY_LOGGED_IN_USER_ID = "logged_in_user_id";
    private static final String KEY_LOCATION_COUNTRY = "location_country";
    private static final String KEY_LOCATION_COUNTRY_CODE = "location_country_code";
    private static final String KEY_LOCATION_NAME = "location_name";
    
    private SharedPreferences prefs;
    
    public SharedPrefsHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    public void saveLoggedInUserId(int userId) {
        prefs.edit().putInt(KEY_LOGGED_IN_USER_ID, userId).apply();
    }
    
    public int getLoggedInUserId() {
        return prefs.getInt(KEY_LOGGED_IN_USER_ID, -1);
    }
    
    public void clearLoggedInUser() {
        prefs.edit().remove(KEY_LOGGED_IN_USER_ID).apply();
    }
    
    public void saveLocation(String country, String countryCode, String locationName) {
        prefs.edit()
            .putString(KEY_LOCATION_COUNTRY, country)
            .putString(KEY_LOCATION_COUNTRY_CODE, countryCode)
            .putString(KEY_LOCATION_NAME, locationName)
            .apply();
    }
    
    public String getLocationCountry() {
        return prefs.getString(KEY_LOCATION_COUNTRY, "");
    }
    
    public String getLocationCountryCode() {
        return prefs.getString(KEY_LOCATION_COUNTRY_CODE, "");
    }
    
    public String getLocationName() {
        return prefs.getString(KEY_LOCATION_NAME, "");
    }
}

