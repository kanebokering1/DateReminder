package com.example.datereminder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.data.AppDatabase;
import com.example.datereminder.data.User;
import com.example.datereminder.utils.SharedPrefsHelper;

public class LoginActivity extends AppCompatActivity {
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView registerTextView;
    private TextView forgotPasswordTextView;
    private AppDatabase database;
    private SharedPrefsHelper prefsHelper;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerTextView = findViewById(R.id.registerTextView);
        forgotPasswordTextView = findViewById(R.id.forgotPasswordTextView);
        
        database = AppDatabase.getDatabase(this);
        prefsHelper = new SharedPrefsHelper(this);
        
        // Check if already logged in
        if (prefsHelper.getLoggedInUserId() != -1) {
            goToMainActivity();
            return;
        }
        
        loginButton.setOnClickListener(v -> attemptLogin());
        
        registerTextView.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
        
        forgotPasswordTextView.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }
    
    private void attemptLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email/Username tidak boleh kosong");
            emailEditText.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password tidak boleh kosong");
            passwordEditText.requestFocus();
            return;
        }
        
        User user = database.userDao().getUserByEmailOrUsername(email);
        
        if (user != null && user.password.equals(password)) {
            prefsHelper.saveLoggedInUserId(user.id);
            Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show();
            goToMainActivity();
        } else {
            Toast.makeText(this, "Email/Username atau password salah", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void goToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

