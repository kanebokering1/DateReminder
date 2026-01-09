package com.example.datereminder.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert
    void insert(User user);
    
    @Query("SELECT * FROM users WHERE email = :email OR username = :email LIMIT 1")
    User getUserByEmailOrUsername(String email);
    
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    User getUserById(int id);
    
    @Query("UPDATE users SET password = :newPassword WHERE email = :email OR username = :email")
    void updatePassword(String email, String newPassword);
}

