package com.example.datereminder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.data.AppDatabase;
import com.example.datereminder.data.User;
import com.example.datereminder.utils.SharedPrefsHelper;

public class SettingsActivity extends AppCompatActivity {
    private TextView nameTextView;
    private TextView emailTextView;
    private TextView usernameTextView;
    private Button logoutButton;
    private AppDatabase database;
    private SharedPrefsHelper prefsHelper;
    private int userId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        nameTextView = findViewById(R.id.nameTextView);
        emailTextView = findViewById(R.id.emailTextView);
        usernameTextView = findViewById(R.id.usernameTextView);
        logoutButton = findViewById(R.id.logoutButton);
        
        database = AppDatabase.getDatabase(this);
        prefsHelper = new SharedPrefsHelper(this);
        userId = prefsHelper.getLoggedInUserId();
        
        if (userId == -1) {
            // Not logged in, go to login
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        
        loadUserProfile();
        
        logoutButton.setOnClickListener(v -> showLogoutDialog());
    }
    
    private void loadUserProfile() {
        User user = database.userDao().getUserById(userId);
        if (user != null) {
            nameTextView.setText(user.name);
            emailTextView.setText(user.email);
            usernameTextView.setText(user.username);
        }
    }
    
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin logout?")
            .setPositiveButton("Ya", (dialog, which) -> {
                prefsHelper.clearLoggedInUser();
                Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("Tidak", null)
            .show();
    }
}

