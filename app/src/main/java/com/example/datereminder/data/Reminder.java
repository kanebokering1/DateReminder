package com.example.datereminder.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reminders")
public class Reminder {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public int userId;
    public String title;
    public String description;
    public long dateTime; // timestamp in milliseconds
    public String date; // formatted date string
    public String time; // formatted time string
    
    public Reminder(int userId, String title, String description, long dateTime, String date, String time) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.date = date;
        this.time = time;
    }
}

