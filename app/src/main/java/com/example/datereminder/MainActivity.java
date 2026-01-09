package com.example.datereminder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.data.AppDatabase;
import com.example.datereminder.data.Reminder;
import com.example.datereminder.data.User;
import com.example.datereminder.utils.SharedPrefsHelper;
import com.example.datereminder.adapters.CalendarAdapter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextView monthYearTextView;
    private GridView calendarGridView;
    private Button prevMonthButton;
    private Button nextMonthButton;
    private Button addReminderButton;
    private CalendarAdapter calendarAdapter;
    private Calendar currentCalendar;
    private AppDatabase database;
    private SharedPrefsHelper prefsHelper;
    private int userId;
    private List<Reminder> allReminders;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        monthYearTextView = findViewById(R.id.monthYearTextView);
        calendarGridView = findViewById(R.id.calendarGridView);
        prevMonthButton = findViewById(R.id.prevMonthButton);
        nextMonthButton = findViewById(R.id.nextMonthButton);
        addReminderButton = findViewById(R.id.addReminderButton);
        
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
        
        currentCalendar = Calendar.getInstance();
        allReminders = database.reminderDao().getRemindersByUser(userId);
        
        setupCalendar();
        
        prevMonthButton.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateCalendar();
        });
        
        nextMonthButton.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateCalendar();
        });
        
        addReminderButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddReminderActivity.class);
            startActivity(intent);
        });
        
        findViewById(R.id.settingsButton).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });
    }
    
    private void setupCalendar() {
        updateCalendar();
        
        calendarAdapter = new CalendarAdapter(this, new ArrayList<>(), currentCalendar, allReminders, new CalendarAdapter.OnDateClickListener() {
            @Override
            public void onDateClick(int year, int month, int day) {
                // Check if there are reminders for this date
                String dateStr = String.format("%02d/%02d/%04d", day, month + 1, year);
                List<Reminder> dateReminders = database.reminderDao().getRemindersByDate(userId, dateStr);
                
                if (dateReminders != null && !dateReminders.isEmpty()) {
                    // Show reminder list
                    Intent intent = new Intent(MainActivity.this, ReminderListActivity.class);
                    intent.putExtra("selectedDate", dateStr);
                    startActivity(intent);
                } else {
                    // Open add reminder with selected date
                    Intent intent = new Intent(MainActivity.this, AddReminderActivity.class);
                    intent.putExtra("selectedYear", year);
                    intent.putExtra("selectedMonth", month);
                    intent.putExtra("selectedDay", day);
                    startActivity(intent);
                }
            }
        });
        
        calendarGridView.setAdapter(calendarAdapter);
    }
    
    private void updateCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", new Locale("id", "ID"));
        monthYearTextView.setText(sdf.format(currentCalendar.getTime()));
        
        // Reload reminders
        allReminders = database.reminderDao().getRemindersByUser(userId);
        
        if (calendarAdapter != null) {
            calendarAdapter.updateCalendar(currentCalendar, allReminders);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh calendar when returning to this activity
        if (userId != -1) {
            allReminders = database.reminderDao().getRemindersByUser(userId);
            if (calendarAdapter != null) {
                calendarAdapter.updateCalendar(currentCalendar, allReminders);
            }
        }
    }
}

