package com.example.datereminder;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.datereminder.utils.LocationHelper;
import com.example.datereminder.utils.SharedPrefsHelper;

public class SplashActivity extends AppCompatActivity {
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private ImageView logoImageView;
    private TextView loadingTextView;
    private LocationHelper locationHelper;
    private SharedPrefsHelper prefsHelper;
    private boolean locationReceived = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        logoImageView = findViewById(R.id.logoImageView);
        loadingTextView = findViewById(R.id.loadingTextView);
        prefsHelper = new SharedPrefsHelper(this);
        locationHelper = new LocationHelper(this);
        
        // Start logo animation
        Animation fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
        fadeIn.setDuration(1000);
        logoImageView.startAnimation(fadeIn);
        
        // Check location permission
        if (checkLocationPermission()) {
            getLocation();
        } else {
            requestLocationPermission();
        }
    }
    
    private boolean checkLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
               ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }
    
    private void requestLocationPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                LOCATION_PERMISSION_REQUEST_CODE);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocation();
            } else {
                // Permission denied, proceed without location
                proceedToWelcome();
            }
        }
    }
    
    private void getLocation() {
        loadingTextView.setText("Membaca lokasi...");
        locationHelper.getCurrentLocation(new LocationHelper.LocationCallback() {
            @Override
            public void onLocationReceived(String country, String countryCode, String locationName) {
                locationReceived = true;
                prefsHelper.saveLocation(country, countryCode, locationName);
                loadingTextView.setText("Lokasi ditemukan!");
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        proceedToWelcome();
                    }
                }, 1000);
            }
            
            @Override
            public void onLocationError(String error) {
                locationReceived = true;
                loadingTextView.setText("Lokasi tidak dapat dibaca");
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        proceedToWelcome();
                    }
                }, 1500);
            }
        });
        
        // Timeout after 5 seconds
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!locationReceived) {
                    proceedToWelcome();
                }
            }
        }, 5000);
    }
    
    private void proceedToWelcome() {
        Intent intent = new Intent(SplashActivity.this, WelcomeActivity.class);
        startActivity(intent);
        finish();
    }
}

