package com.example.datereminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.utils.LocationHelper;
import com.example.datereminder.utils.SharedPrefsHelper;

public class WelcomeActivity extends AppCompatActivity {
    private TextView greetingTextView;
    private TextView locationTextView;
    private Button enterButton;
    private SharedPrefsHelper prefsHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);
        
        greetingTextView = findViewById(R.id.greetingTextView);
        locationTextView = findViewById(R.id.locationTextView);
        enterButton = findViewById(R.id.enterButton);
        prefsHelper = new SharedPrefsHelper(this);
        
        setupWelcomeContent();
        
        enterButton.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }
    
    private void setupWelcomeContent() {
        String countryCode = prefsHelper.getLocationCountryCode();
        String country = prefsHelper.getLocationCountry();
        String locationName = prefsHelper.getLocationName();
        
        // Get greeting based on country
        String greeting = LocationHelper.getGreetingByCountry(countryCode);
        greetingTextView.setText(greeting + "!");
        
        // Display location
        if (locationName != null && !locationName.isEmpty()) {
            locationTextView.setText(locationName + ", " + country);
        } else if (country != null && !country.isEmpty()) {
            locationTextView.setText(country);
        } else {
            locationTextView.setText("Lokasi tidak tersedia");
        }
    }
}

