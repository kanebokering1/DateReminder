package com.example.datereminder.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import com.example.datereminder.R;
import com.example.datereminder.data.Reminder;
import java.util.List;

public class ReminderListAdapter extends BaseAdapter {
    private Context context;
    private List<Reminder> reminders;
    private LayoutInflater inflater;
    private OnReminderActionListener listener;
    
    public interface OnReminderActionListener {
        void onEditClick(Reminder reminder);
        void onDeleteClick(Reminder reminder);
    }
    
    public ReminderListAdapter(Context context, List<Reminder> reminders) {
        this.context = context;
        this.reminders = reminders;
        this.inflater = LayoutInflater.from(context);
    }
    
    public void setOnReminderActionListener(OnReminderActionListener listener) {
        this.listener = listener;
    }
    
    @Override
    public int getCount() {
        return reminders != null ? reminders.size() : 0;
    }
    
    @Override
    public Object getItem(int position) {
        return reminders.get(position);
    }
    
    @Override
    public long getItemId(int position) {
        return reminders.get(position).id;
    }
    
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_reminder, parent, false);
        }
        
        Reminder reminder = reminders.get(position);
        
        TextView titleTextView = convertView.findViewById(R.id.titleTextView);
        TextView dateTimeTextView = convertView.findViewById(R.id.dateTimeTextView);
        TextView descriptionTextView = convertView.findViewById(R.id.descriptionTextView);
        Button editButton = convertView.findViewById(R.id.editButton);
        Button deleteButton = convertView.findViewById(R.id.deleteButton);
        
        titleTextView.setText(reminder.title);
        dateTimeTextView.setText(reminder.date + " " + reminder.time);
        
        if (reminder.description != null && !reminder.description.isEmpty()) {
            descriptionTextView.setText(reminder.description);
            descriptionTextView.setVisibility(View.VISIBLE);
        } else {
            descriptionTextView.setVisibility(View.GONE);
        }
        
        editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(reminder);
            }
        });
        
        deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(reminder);
            }
        });
        
        return convertView;
    }
}

