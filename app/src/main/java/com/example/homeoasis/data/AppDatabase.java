package com.example.homeoasis.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.homeoasis.model.MyPlant;

@Database(entities = {MyPlant.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instance;

    public abstract PlantDao plantDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "home_oasis_db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
