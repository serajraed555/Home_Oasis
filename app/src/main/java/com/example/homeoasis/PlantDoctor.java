package com.example.homeoasis;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class PlantDoctor extends AppCompatActivity {

    private ImageView imgPlant;
    private TextView txtResult, txtTitle;
    private ProgressBar progressBar;
    private MaterialButton btnCapture, btnAnalyze;

    private Bitmap selectedBitmap = null;

    // لانشر للكاميرا
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    selectedBitmap = (Bitmap) extras.get("data");
                    if (selectedBitmap != null) {
                        imgPlant.setImageBitmap(selectedBitmap);
                        txtResult.setText("تم التقاط الصورة بنجاح. اضغط على تحليل لبدء الفحص.");
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plant_doctor);

        // ربط العناصر
        imgPlant = findViewById(R.id.imgPlant);
        txtResult = findViewById(R.id.txtResult);
        txtTitle = findViewById(R.id.txtTitle);
        progressBar = findViewById(R.id.progressBar);
        btnCapture = findViewById(R.id.btnCapture);
        btnAnalyze = findViewById(R.id.btnAnalyze);

        // التقاط صورة
        btnCapture.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                cameraLauncher.launch(takePictureIntent);
            } catch (Exception e) {
                Toast.makeText(this, "تعذر فتح الكاميرا: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // تحليل الصورة
        btnAnalyze.setOnClickListener(v -> {
            if (selectedBitmap == null) {
                Toast.makeText(this, "يرجى التقاط صورة للنبتة أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            analyzeImage(selectedBitmap);
        });
    }

    private void analyzeImage(Bitmap bitmap) {
        progressBar.setVisibility(View.VISIBLE);
        btnAnalyze.setEnabled(false);
        txtResult.setText("جاري تحليل النبتة... يرجى الانتظار");
        txtTitle.setVisibility(View.GONE);

        new Thread(() -> {
            try {
                OpenRouterManager manager = new OpenRouterManager();
                String result = manager.analyzePlant(bitmap);

                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnAnalyze.setEnabled(true);
                    txtTitle.setVisibility(View.VISIBLE);
                    txtResult.setText(result);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnAnalyze.setEnabled(true);
                    txtResult.setText("حدث خطأ أثناء التحليل: " + e.getMessage());
                });
            }
        }).start();
    }
}
