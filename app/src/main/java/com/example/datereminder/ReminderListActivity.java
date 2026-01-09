package com.example.datereminder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.datereminder.adapters.ReminderListAdapter;
import com.example.datereminder.data.AppDatabase;
import com.example.datereminder.data.Reminder;
import com.example.datereminder.utils.SharedPrefsHelper;
import java.util.List;

public class ReminderListActivity extends AppCompatActivity {
    private TextView dateTextView;
    private ListView reminderListView;
    private AppDatabase database;
    private SharedPrefsHelper prefsHelper;
    private int userId;
    private String selectedDate;
    private List<Reminder> reminders;
    private ReminderListAdapter adapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_list);
        
        dateTextView = findViewById(R.id.dateTextView);
        reminderListView = findViewById(R.id.reminderListView);
        
        database = AppDatabase.getDatabase(this);
        prefsHelper = new SharedPrefsHelper(this);
        userId = prefsHelper.getLoggedInUserId();
        
        selectedDate = getIntent().getStringExtra("selectedDate");
        if (selectedDate != null) {
            dateTextView.setText("Pengingat - " + selectedDate);
            loadReminders();
        } else {
            // Show all reminders
            dateTextView.setText("Semua Pengingat");
            reminders = database.reminderDao().getRemindersByUser(userId);
            setupAdapter();
        }
    }
    
    private void loadReminders() {
        if (selectedDate != null) {
            reminders = database.reminderDao().getRemindersByDate(userId, selectedDate);
        } else {
            reminders = database.reminderDao().getRemindersByUser(userId);
        }
        setupAdapter();
    }
    
    private void setupAdapter() {
        adapter = new ReminderListAdapter(this, reminders);
        adapter.setOnReminderActionListener(new ReminderListAdapter.OnReminderActionListener() {
            @Override
            public void onEditClick(Reminder reminder) {
                Intent intent = new Intent(ReminderListActivity.this, AddReminderActivity.class);
                intent.putExtra("reminderId", reminder.id);
                startActivity(intent);
            }
            
            @Override
            public void onDeleteClick(Reminder reminder) {
                showDeleteDialog(reminder);
            }
        });
        reminderListView.setAdapter(adapter);
    }
    
    private void showDeleteDialog(Reminder reminder) {
        new AlertDialog.Builder(this)
            .setTitle("Hapus Pengingat")
            .setMessage("Apakah Anda yakin ingin menghapus pengingat \"" + reminder.title + "\"?")
            .setPositiveButton("Hapus", (dialog, which) -> {
                database.reminderDao().delete(reminder);
                loadReminders();
            })
            .setNegativeButton("Batal", null)
            .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        loadReminders();
    }
}

