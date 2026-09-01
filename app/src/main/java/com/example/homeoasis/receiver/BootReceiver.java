package com.example.homeoasis.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.example.homeoasis.data.AppDatabase;
import com.example.homeoasis.model.MyPlant;
import com.example.homeoasis.utils.ReminderHelper;
import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // إعادة جدولة كافة المواعيد عند تشغيل الجهاز
            new Thread(() -> {
                AppDatabase db = AppDatabase.getInstance(context);
                List<MyPlant> myPlants = db.plantDao().getAllPlantsEver();
                for (MyPlant plant : myPlants) {
                    ReminderHelper.scheduleWateringReminder(context, plant);
                }
            }).start();
        }
    }
}
