package com.example.homeoasis.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "my_plants")
public class MyPlant {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String userId; // معرف المستخدم لضمان خصوصية البيانات لكل حساب
    private String name;
    private String category;
    private long datePlanted;
    private long lastWatered;
    private int wateringIntervalDays;
    private int imageResId;

    public MyPlant(String userId, String name, String category, int wateringIntervalDays, int imageResId) {
        this.userId = userId;
        this.name = name;
        this.category = category;
        this.wateringIntervalDays = wateringIntervalDays;
        this.imageResId = imageResId;
        this.datePlanted = System.currentTimeMillis();
        this.lastWatered = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public long getDatePlanted() { return datePlanted; }
    public void setDatePlanted(long datePlanted) { this.datePlanted = datePlanted; }
    
    public long getLastWatered() { return lastWatered; }
    public void setLastWatered(long lastWatered) { this.lastWatered = lastWatered; }
    
    public int getWateringIntervalDays() { return wateringIntervalDays; }
    public void setWateringIntervalDays(int wateringIntervalDays) { this.wateringIntervalDays = wateringIntervalDays; }
    
    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public long getNextWateringTime() {
        return lastWatered + (wateringIntervalDays * 24L * 60L * 60L * 1000L);
    }

    public int getHealthPercentage() {
        long now = System.currentTimeMillis();
        long last = lastWatered;
        long next = getNextWateringTime();
        long totalWindow = next - last;
        
        if (now <= last) return 100;
        
        if (now < next) {
            // تنقص الصحة من 100 إلى 71% مع اقتراب الموعد
            long elapsed = now - last;
            float ratio = (float) elapsed / totalWindow;
            return (int) (100 - (ratio * 29)); 
        } else {
            // بعد فوات الموعد، تنقص من 70% فما دون بناءً على التأخير
            long delayed = now - next;
            int penalty = (int) (delayed / (6L * 60L * 60L * 1000L)) * 10;
            return Math.max(0, 70 - penalty);
        }
    }
}
