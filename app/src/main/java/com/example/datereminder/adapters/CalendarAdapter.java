package com.example.datereminder.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.example.datereminder.R;
import com.example.datereminder.data.Reminder;
import java.util.Calendar;
import java.util.List;

public class CalendarAdapter extends BaseAdapter {
    private Context context;
    private List<String> days;
    private Calendar calendar;
    private List<Reminder> reminders;
    private OnDateClickListener listener;
    
    public interface OnDateClickListener {
        void onDateClick(int year, int month, int day);
    }
    
    public CalendarAdapter(Context context, List<String> days, Calendar calendar, List<Reminder> reminders, OnDateClickListener listener) {
        this.context = context;
        this.days = days;
        this.calendar = calendar;
        this.reminders = reminders;
        this.listener = listener;
        updateCalendar(calendar, reminders);
    }
    
    public void updateCalendar(Calendar calendar, List<Reminder> reminders) {
        this.calendar = (Calendar) calendar.clone();
        this.reminders = reminders;
        
        // Get first day of month
        Calendar firstDay = (Calendar) calendar.clone();
        firstDay.set(Calendar.DAY_OF_MONTH, 1);
        int firstDayOfWeek = firstDay.get(Calendar.DAY_OF_WEEK);
        
        // Get days in month
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        
        // Create list of days
        days = new java.util.ArrayList<>();
        
        // Add empty cells for days before month starts
        int startDay = firstDayOfWeek == Calendar.SUNDAY ? 6 : firstDayOfWeek - 2;
        for (int i = 0; i < startDay; i++) {
            days.add("");
        }
        
        // Add days of month
        for (int i = 1; i <= daysInMonth; i++) {
            days.add(String.valueOf(i));
        }
        
        notifyDataSetChanged();
    }
    
    @Override
    public int getCount() {
        return days.size();
    }
    
    @Override
    public Object getItem(int position) {
        return days.get(position);
    }
    
    @Override
    public long getItemId(int position) {
        return position;
    }
    
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false);
        }
        
        TextView dayTextView = convertView.findViewById(R.id.dayTextView);
        View indicatorView = convertView.findViewById(R.id.indicatorView);
        
        String day = days.get(position);
        
        if (day.isEmpty()) {
            dayTextView.setText("");
            indicatorView.setVisibility(View.GONE);
            convertView.setClickable(false);
            convertView.setBackgroundColor(Color.TRANSPARENT);
        } else {
            int dayInt = Integer.parseInt(day);
            dayTextView.setText(day);
            
            // Check if this date has reminders
            boolean hasReminder = hasReminderForDate(dayInt);
            if (hasReminder) {
                indicatorView.setVisibility(View.VISIBLE);
            } else {
                indicatorView.setVisibility(View.GONE);
            }
            
            // Highlight today
            Calendar today = Calendar.getInstance();
            if (calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                dayInt == today.get(Calendar.DAY_OF_MONTH)) {
                convertView.setBackgroundColor(0x33FF5722);
            } else {
                convertView.setBackgroundColor(Color.TRANSPARENT);
            }
            
            convertView.setClickable(true);
            final int finalDay = dayInt;
            convertView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDateClick(
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        finalDay
                    );
                }
            });
        }
        
        return convertView;
    }
    
    private boolean hasReminderForDate(int day) {
        if (reminders == null) return false;
        
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1; // Calendar.MONTH is 0-based
        
        String dateStr = String.format("%02d/%02d/%04d", day, month, year);
        
        for (Reminder reminder : reminders) {
            if (reminder.date != null && reminder.date.equals(dateStr)) {
                return true;
            }
        }
        return false;
    }
}

