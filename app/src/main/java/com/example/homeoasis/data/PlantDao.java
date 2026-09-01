package com.example.homeoasis.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.homeoasis.model.MyPlant;
import java.util.List;

@Dao
public interface PlantDao {
    @Insert
    void insert(MyPlant plant);

    @Update
    void update(MyPlant plant);

    @Delete
    void delete(MyPlant plant);

    @Query("SELECT * FROM my_plants WHERE userId = :userId ORDER BY datePlanted DESC")
    List<MyPlant> getAllMyPlants(String userId);

    @Query("SELECT * FROM my_plants")
    List<MyPlant> getAllPlantsEver();

    @Query("SELECT * FROM my_plants WHERE id = :id")
    MyPlant getPlantById(int id);

    @Query("SELECT * FROM my_plants WHERE name = :name AND userId = :userId LIMIT 1")
    MyPlant getPlantByName(String name, String userId);
}
