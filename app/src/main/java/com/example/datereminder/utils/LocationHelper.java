package com.example.datereminder.utils;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.util.Log;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.Task;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationHelper {
    private static final String TAG = "LocationHelper";
    private FusedLocationProviderClient fusedLocationClient;
    private Context context;
    private LocationCallback callback;
    
    public interface LocationCallback {
        void onLocationReceived(String country, String countryCode, String locationName);
        void onLocationError(String error);
    }
    
    public LocationHelper(Context context) {
        this.context = context;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }
    
    public void getCurrentLocation(LocationCallback callback) {
        this.callback = callback;
        
        // Check permission first
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (callback != null) {
                callback.onLocationError("Location permission not granted");
            }
            return;
        }
        
        try {
            // First try to get last known location
            Task<Location> locationTask = fusedLocationClient.getLastLocation();
            locationTask.addOnSuccessListener(location -> {
                if (location != null) {
                    getAddressFromLocation(location);
                } else {
                    // If last location is null, request current location
                    requestCurrentLocation();
                }
            }).addOnFailureListener(e -> {
                Log.e(TAG, "Error getting last location", e);
                // Try LocationManager as fallback
                getLocationFromManager();
            });
        } catch (SecurityException e) {
            Log.e(TAG, "Location permission not granted", e);
            if (callback != null) {
                callback.onLocationError("Location permission not granted");
            }
        }
    }
    
    private void requestCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (callback != null) {
                callback.onLocationError("Location permission not granted");
            }
            return;
        }
        
        try {
            CurrentLocationRequest currentLocationRequest = new CurrentLocationRequest.Builder()
                    .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                    .setDurationMillis(10000)
                    .setMaxUpdateAgeMillis(5000)
                    .build();
            
            fusedLocationClient.getCurrentLocation(currentLocationRequest, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            getAddressFromLocation(location);
                        } else {
                            // Try LocationManager as fallback
                            getLocationFromManager();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error getting current location", e);
                        getLocationFromManager();
                    });
        } catch (SecurityException e) {
            Log.e(TAG, "Location permission not granted", e);
            getLocationFromManager();
        }
    }
    
    private void getLocationFromManager() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            if (callback != null) {
                callback.onLocationError("Location permission not granted");
            }
            return;
        }
        
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (locationManager == null) {
            if (callback != null) {
                callback.onLocationError("Location service not available");
            }
            return;
        }
        
        try {
            // Try GPS first
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (location != null) {
                    getAddressFromLocation(location);
                    return;
                }
            }
            
            // Try Network
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                Location location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                if (location != null) {
                    getAddressFromLocation(location);
                    return;
                }
            }
            
            // Try Passive
            Location location = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER);
            if (location != null) {
                getAddressFromLocation(location);
            } else {
                if (callback != null) {
                    callback.onLocationError("Unable to get location. Please enable location services.");
                }
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Location permission not granted", e);
            if (callback != null) {
                callback.onLocationError("Location permission not granted");
            }
        }
    }
    
    private void getAddressFromLocation(Location location) {
        if (!Geocoder.isPresent()) {
            Log.w(TAG, "Geocoder is not present");
            // Use default location based on locale
            Locale locale = Locale.getDefault();
            String countryCode = locale.getCountry();
            String country = locale.getDisplayCountry();
            String locationName = locale.getDisplayName();
            
            if (callback != null) {
                callback.onLocationReceived(country != null ? country : "Unknown", 
                                          countryCode != null ? countryCode : "US", 
                                          locationName != null ? locationName : "Unknown Location");
            }
            return;
        }
        
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(
                    location.getLatitude(),
                    location.getLongitude(),
                    1
            );
            
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                String country = address.getCountryName();
                String countryCode = address.getCountryCode();
                String locationName = address.getLocality();
                if (locationName == null || locationName.isEmpty()) {
                    locationName = address.getAdminArea();
                }
                if (locationName == null || locationName.isEmpty()) {
                    locationName = address.getSubAdminArea();
                }
                if (locationName == null || locationName.isEmpty()) {
                    locationName = country;
                }
                
                if (callback != null) {
                    callback.onLocationReceived(
                        country != null ? country : "Unknown",
                        countryCode != null ? countryCode : "US",
                        locationName != null ? locationName : "Unknown Location"
                    );
                }
            } else {
                // Fallback to locale-based location
                Locale locale = Locale.getDefault();
                String countryCode = locale.getCountry();
                String country = locale.getDisplayCountry();
                String locationName = locale.getDisplayName();
                
                if (callback != null) {
                    callback.onLocationReceived(
                        country != null ? country : "Unknown",
                        countryCode != null ? countryCode : "US",
                        locationName != null ? locationName : "Unknown Location"
                    );
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Error getting address", e);
            // Fallback to locale-based location
            Locale locale = Locale.getDefault();
            String countryCode = locale.getCountry();
            String country = locale.getDisplayCountry();
            String locationName = locale.getDisplayName();
            
            if (callback != null) {
                callback.onLocationReceived(
                    country != null ? country : "Unknown",
                    countryCode != null ? countryCode : "US",
                    locationName != null ? locationName : "Unknown Location"
                );
            }
        }
    }
    
    public static String getGreetingByCountry(String countryCode) {
        if (countryCode == null) {
            return "Hello";
        }
        
        String code = countryCode.toLowerCase();
        switch (code) {
            case "id":
                return "Halo";
            case "en":
            case "us":
            case "gb":
            case "au":
            case "ca":
                return "Hello";
            case "es":
            case "mx":
            case "ar":
                return "Hola";
            case "fr":
                return "Bonjour";
            case "de":
                return "Guten Tag";
            case "it":
                return "Ciao";
            case "pt":
            case "br":
                return "Olá";
            case "ru":
                return "Привет";
            case "ja":
                return "こんにちは";
            case "zh":
            case "cn":
                return "你好";
            case "ko":
                return "안녕하세요";
            case "th":
                return "สวัสดี";
            case "vi":
                return "Xin chào";
            case "ms":
            case "my":
                return "Selamat";
            default:
                return "Hello";
        }
    }
}

