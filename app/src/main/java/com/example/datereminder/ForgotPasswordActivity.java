package com.example.datereminder;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.data.AppDatabase;
import com.example.datereminder.data.User;

public class ForgotPasswordActivity extends AppCompatActivity {
    private EditText emailEditText;
    private EditText newPasswordEditText;
    private EditText confirmPasswordEditText;
    private Button resetButton;
    private AppDatabase database;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        
        emailEditText = findViewById(R.id.emailEditText);
        newPasswordEditText = findViewById(R.id.newPasswordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        resetButton = findViewById(R.id.resetButton);
        
        database = AppDatabase.getDatabase(this);
        
        resetButton.setOnClickListener(v -> attemptReset());
    }
    
    private void attemptReset() {
        String email = emailEditText.getText().toString().trim();
        String newPassword = newPasswordEditText.getText().toString();
        String confirmPassword = confirmPasswordEditText.getText().toString();
        
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email/Username tidak boleh kosong");
            emailEditText.requestFocus();
            return;
        }
        
        if (TextUtils.isEmpty(newPassword)) {
            newPasswordEditText.setError("Password baru tidak boleh kosong");
            newPasswordEditText.requestFocus();
            return;
        }
        
        if (newPassword.length() < 6) {
            newPasswordEditText.setError("Password minimal 6 karakter");
            newPasswordEditText.requestFocus();
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Password tidak cocok");
            confirmPasswordEditText.requestFocus();
            return;
        }
        
        User user = database.userDao().getUserByEmailOrUsername(email);
        
        if (user != null) {
            database.userDao().updatePassword(email, newPassword);
            Toast.makeText(this, "Password berhasil direset! Silakan login", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Email/Username tidak ditemukan", Toast.LENGTH_SHORT).show();
        }
    }
}

