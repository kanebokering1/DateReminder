package com.example.datereminder;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.data.AppDatabase;
import com.example.datereminder.data.Reminder;
import com.example.datereminder.utils.SharedPrefsHelper;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddReminderActivity extends AppCompatActivity {
    private EditText titleEditText;
    private EditText descriptionEditText;
    private TextView dateTextView;
    private TextView timeTextView;
    private Button saveButton;
    private Button deleteButton;
    private AppDatabase database;
    private SharedPrefsHelper prefsHelper;
    private int userId;
    private Calendar selectedDateTime;
    private Reminder editingReminder;
    private SimpleDateFormat dateFormat;
    private SimpleDateFormat timeFormat;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_reminder);
        
        titleEditText = findViewById(R.id.titleEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        dateTextView = findViewById(R.id.dateTextView);
        timeTextView = findViewById(R.id.timeTextView);
        saveButton = findViewById(R.id.saveButton);
        deleteButton = findViewById(R.id.deleteButton);
        
        database = AppDatabase.getDatabase(this);
        prefsHelper = new SharedPrefsHelper(this);
        userId = prefsHelper.getLoggedInUserId();
        
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", new Locale("id", "ID"));
        timeFormat = new SimpleDateFormat("HH:mm", new Locale("id", "ID"));
        
        selectedDateTime = Calendar.getInstance();
        
        // Check if editing existing reminder
        int reminderId = getIntent().getIntExtra("reminderId", -1);
        if (reminderId != -1) {
            editingReminder = database.reminderDao().getReminderById(reminderId);
            if (editingReminder != null) {
                loadReminderData();
                deleteButton.setVisibility(View.VISIBLE);
            }
        } else {
            // Check if date was selected from calendar
            int year = getIntent().getIntExtra("selectedYear", -1);
            int month = getIntent().getIntExtra("selectedMonth", -1);
            int day = getIntent().getIntExtra("selectedDay", -1);
            
            if (year != -1 && month != -1 && day != -1) {
                selectedDateTime.set(year, month, day);
            }
        }
        
        updateDateTimeDisplay();
        
        dateTextView.setOnClickListener(v -> showDatePicker());
        timeTextView.setOnClickListener(v -> showTimePicker());
        
        saveButton.setOnClickListener(v -> saveReminder());
        
        deleteButton.setOnClickListener(v -> deleteReminder());
    }
    
    private void loadReminderData() {
        titleEditText.setText(editingReminder.title);
        descriptionEditText.setText(editingReminder.description);
        
        // Parse date and time from reminder
        try {
            String[] dateParts = editingReminder.date.split("/");
            String[] timeParts = editingReminder.time.split(":");
            
            if (dateParts.length == 3 && timeParts.length == 2) {
                selectedDateTime.set(
                    Integer.parseInt(dateParts[2]),
                    Integer.parseInt(dateParts[1]) - 1,
                    Integer.parseInt(dateParts[0]),
                    Integer.parseInt(timeParts[0]),
                    Integer.parseInt(timeParts[1])
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                selectedDateTime.set(year, month, dayOfMonth);
                updateDateTimeDisplay();
            },
            selectedDateTime.get(Calendar.YEAR),
            selectedDateTime.get(Calendar.MONTH),
            selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
    
    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            this,
            (view, hourOfDay, minute) -> {
                selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedDateTime.set(Calendar.MINUTE, minute);
                updateDateTimeDisplay();
            },
            selectedDateTime.get(Calendar.HOUR_OF_DAY),
            selectedDateTime.get(Calendar.MINUTE),
            true
        );
        timePickerDialog.show();
    }
    
    private void updateDateTimeDisplay() {
        dateTextView.setText(dateFormat.format(selectedDateTime.getTime()));
        timeTextView.setText(timeFormat.format(selectedDateTime.getTime()));
    }
    
    private void saveReminder() {
        String title = titleEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        
        if (TextUtils.isEmpty(title)) {
            titleEditText.setError("Judul tidak boleh kosong");
            titleEditText.requestFocus();
            return;
        }
        
        String date = dateFormat.format(selectedDateTime.getTime());
        String time = timeFormat.format(selectedDateTime.getTime());
        long dateTime = selectedDateTime.getTimeInMillis();
        
        if (editingReminder != null) {
            // Update existing reminder
            editingReminder.title = title;
            editingReminder.description = description;
            editingReminder.date = date;
            editingReminder.time = time;
            editingReminder.dateTime = dateTime;
            database.reminderDao().update(editingReminder);
            Toast.makeText(this, "Pengingat berhasil diperbarui", Toast.LENGTH_SHORT).show();
        } else {
            // Create new reminder
            Reminder reminder = new Reminder(userId, title, description, dateTime, date, time);
            database.reminderDao().insert(reminder);
            Toast.makeText(this, "Pengingat berhasil ditambahkan", Toast.LENGTH_SHORT).show();
        }
        
        finish();
    }
    
    private void deleteReminder() {
        if (editingReminder != null) {
            database.reminderDao().delete(editingReminder);
            Toast.makeText(this, "Pengingat berhasil dihapus", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}

