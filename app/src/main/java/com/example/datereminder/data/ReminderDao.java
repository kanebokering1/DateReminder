package com.example.datereminder.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ReminderDao {
    @Insert
    void insert(Reminder reminder);
    
    @Update
    void update(Reminder reminder);
    
    @Delete
    void delete(Reminder reminder);
    
    @Query("SELECT * FROM reminders WHERE userId = :userId ORDER BY dateTime ASC")
    List<Reminder> getRemindersByUser(int userId);
    
    @Query("SELECT * FROM reminders WHERE userId = :userId AND date = :date ORDER BY dateTime ASC")
    List<Reminder> getRemindersByDate(int userId, String date);
    
    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    Reminder getReminderById(int id);
}

