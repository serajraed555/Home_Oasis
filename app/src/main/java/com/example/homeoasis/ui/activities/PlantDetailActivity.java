package com.example.homeoasis.ui.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.homeoasis.R;
import com.example.homeoasis.data.AppDatabase;
import com.example.homeoasis.model.MyPlant;
import com.example.homeoasis.utils.ReminderHelper;
import java.util.Calendar;
import java.util.List;

public class PlantDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plant_detail);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        TextView tvName = findViewById(R.id.tv_detail_name);
        TextView tvCategory = findViewById(R.id.tv_detail_category);
        TextView tvWatering = findViewById(R.id.tv_detail_watering);
        TextView tvSun = findViewById(R.id.tv_detail_sun);
        TextView tvSeason = findViewById(R.id.tv_detail_season);
        TextView tvSoil = findViewById(R.id.tv_detail_soil);
        TextView tvMonths = findViewById(R.id.tv_detail_months);
        TextView tvDescription = findViewById(R.id.tv_detail_description);
        TextView tvPlantingMethod = findViewById(R.id.tv_detail_planting_method);
        ImageView imgPlant = findViewById(R.id.img_plant_detail);

        String name = getIntent().getStringExtra("name");
        String category = getIntent().getStringExtra("category");
        String watering = getIntent().getStringExtra("watering");
        String sun = getIntent().getStringExtra("sun");
        String season = getIntent().getStringExtra("season");
        String soil = getIntent().getStringExtra("soil");
        String description = getIntent().getStringExtra("description");
        String plantingMethod = getIntent().getStringExtra("plantingMethod");
        int imageResId = getIntent().getIntExtra("imageResId", R.drawable.pot1);
        int startMonth = getIntent().getIntExtra("startMonth", 1);
        int endMonth = getIntent().getIntExtra("endMonth", 12);

        tvName.setText(name);
        tvCategory.setText(category);
        tvWatering.setText(watering);
        tvSun.setText(sun);
        tvSeason.setText(season);
        tvSoil.setText(soil);
        tvDescription.setText(description);
        tvPlantingMethod.setText(plantingMethod);
        tvMonths.setText(getString(R.string.months_range_format, startMonth, endMonth));
        imgPlant.setImageResource(imageResId);

        findViewById(R.id.btn_add_to_garden).setOnClickListener(v -> checkSeasonAndAdd(name, category, watering, imageResId, startMonth, endMonth));
    }

    private void checkSeasonAndAdd(String name, String category, String watering, int imageResId, int startMonth, int endMonth) {
        int currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1;
        boolean isCorrectSeason = (startMonth <= endMonth) ? (currentMonth >= startMonth && currentMonth <= endMonth) : (currentMonth >= startMonth || currentMonth <= endMonth);
        if (isCorrectSeason) {
            savePlantToGarden(name, category, watering, imageResId);
        } else {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.out_of_season_title))
                    .setMessage(getString(R.string.out_of_season_msg, currentMonth, name))
                    .setPositiveButton(getString(R.string.yes_try), (dialog, which) -> savePlantToGarden(name, category, watering, imageResId))
                    .setNegativeButton(getString(R.string.cancel_btn), null)
                    .show();
        }
    }

    private void savePlantToGarden(String name, String category, String watering, int imageResId) {
        findViewById(R.id.btn_add_to_garden).setEnabled(false);
        new Thread(() -> {
            try {
                com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
                String userId = (user != null) ? user.getUid() : "GUEST_USER";

                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                // التأكد من عدم التكرار لنفس المستخدم
                MyPlant existing = db.plantDao().getPlantByName(name, userId);
                if (existing != null) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, getString(R.string.already_in_garden), Toast.LENGTH_SHORT).show();
                        findViewById(R.id.btn_add_to_garden).setEnabled(true);
                    });
                    return;
                }

                int interval = 3;
                if (watering.contains("يومي") || watering.contains("يومياً") || watering.contains("وفير") || watering.contains("غزير")) {
                    interval = 1;
                } else if (watering.contains("يومين")) {
                    interval = 2;
                }
                
                MyPlant myPlant = new MyPlant(userId, name, category, interval, imageResId);
                db.plantDao().insert(myPlant);
                
                // جلب النسخة المخزنة لجدولة التنبيه
                MyPlant savedPlant = db.plantDao().getPlantByName(name, userId);
                if (savedPlant != null) {
                    ReminderHelper.scheduleWateringReminder(getApplicationContext(), savedPlant);
                }

                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.added_to_garden), Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    findViewById(R.id.btn_add_to_garden).setEnabled(true);
                    Toast.makeText(this, "حدث خطأ أثناء الحفظ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}
