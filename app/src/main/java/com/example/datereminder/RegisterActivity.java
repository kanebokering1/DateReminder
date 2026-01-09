package com.example.datereminder;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.data.AppDatabase;
import com.example.datereminder.data.User;

public class RegisterActivity extends AppCompatActivity {
    private EditText nameEditText;
    private EditText emailEditText;
    private EditText usernameEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button registerButton;
    private AppDatabase database;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        
        database = AppDatabase.getDatabase(this);
        
        registerButton.setOnClickListener(v -> attemptRegister());
    }
    
    private void attemptRegister() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        String confirmPassword = confirmPasswordEditText.getText().toString();
        
        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Nama tidak boleh kosong");
            nameEditText.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email tidak boleh kosong");
            emailEditText.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(username)) {
            usernameEditText.setError("Username tidak boleh kosong");
            usernameEditText.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password tidak boleh kosong");
            passwordEditText.requestFocus();
            return;
        }
        
        if (password.length() < 6) {
            passwordEditText.setError("Password minimal 6 karakter");
            passwordEditText.requestFocus();
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Password tidak cocok");
            confirmPasswordEditText.requestFocus();
            return;
        }
        
        // Check if email or username already exists
        User existingUser = database.userDao().getUserByEmailOrUsername(email);
        if (existingUser != null) {
            emailEditText.setError("Email/Username sudah terdaftar");
            emailEditText.requestFocus();
            return;
        }
        
        existingUser = database.userDao().getUserByEmailOrUsername(username);
        if (existingUser != null) {
            usernameEditText.setError("Username sudah terdaftar");
            usernameEditText.requestFocus();
            return;
        }
        
        // Create new user
        User newUser = new User(email, username, password, name);
        database.userDao().insert(newUser);
        
        Toast.makeText(this, "Registrasi berhasil! Silakan login", Toast.LENGTH_SHORT).show();
        finish();
    }
}

