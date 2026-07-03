package com.example.homeoasis;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class PlantDoctorFragment extends Fragment {

    private ImageView imgPlant;
    private TextView txtResult, txtTitle;
    private ProgressBar progressBar;
    private MaterialButton btnCapture, btnAnalyze;

    private Bitmap selectedBitmap = null;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    selectedBitmap = (Bitmap) extras.get("data");
                    if (selectedBitmap != null) {
                        imgPlant.setImageBitmap(selectedBitmap);
                        txtResult.setText("تم التقاط الصورة بنجاح. اضغط على تحليل لبدء الفحص.");
                    }
                }
            }
    );

    public PlantDoctorFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_plant_doctor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        imgPlant = view.findViewById(R.id.imgPlant);
        txtResult = view.findViewById(R.id.txtResult);
        txtTitle = view.findViewById(R.id.txtTitle);
        progressBar = view.findViewById(R.id.progressBar);
        btnCapture = view.findViewById(R.id.btnCapture);
        btnAnalyze = view.findViewById(R.id.btnAnalyze);

        btnCapture.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                cameraLauncher.launch(takePictureIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "تعذر فتح الكاميرا: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnAnalyze.setOnClickListener(v -> {
            if (selectedBitmap == null) {
                Toast.makeText(getContext(), "يرجى التقاط صورة للنبتة أولاً", Toast.LENGTH_SHORT).show();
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

                if (isAdded()) {
                    getActivity().runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        btnAnalyze.setEnabled(true);
                        txtTitle.setVisibility(View.VISIBLE);
                        txtResult.setText(result);
                    });
                }

            } catch (Exception e) {
                if (isAdded()) {
                    getActivity().runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        btnAnalyze.setEnabled(true);
                        txtResult.setText("حدث خطأ أثناء التحليل: " + e.getMessage());
                    });
                }
            }
        }).start();
    }
}
