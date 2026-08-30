package com.example.homeoasis.receiver;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import com.example.homeoasis.R;
import com.example.homeoasis.data.AppDatabase;
import com.example.homeoasis.model.MyPlant;
import com.example.homeoasis.utils.ReminderHelper;

public class WateringActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int plantId = intent.getIntExtra("plantId", -1);
        if (plantId != -1) {
            new Thread(() -> {
                AppDatabase db = AppDatabase.getInstance(context);
                MyPlant plant = db.plantDao().getPlantById(plantId);
                if (plant != null) {
                    plant.setLastWatered(System.currentTimeMillis());
                    db.plantDao().update(plant);
                    
                    // Schedule next reminder
                    ReminderHelper.scheduleWateringReminder(context, plant);
                    
                    // Cancel notification
                    NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
                    notificationManager.cancel(plantId);
                }
            }).start();
            Toast.makeText(context, context.getString(R.string.watered_success), Toast.LENGTH_SHORT).show();
        }
    }
}
