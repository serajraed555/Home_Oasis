package com.example.homeoasis.ui.fragments;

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
import com.example.homeoasis.R;
import com.example.homeoasis.network.OpenRouterManager;

public class PlantDoctorFragment extends Fragment {
    private ImageView imgPlant;
    private TextView txtResult;
    private ProgressBar progressBar;
    private View btnCapture, btnAnalyze;
    private Bitmap selectedBitmap = null;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    selectedBitmap = (Bitmap) (extras != null ? extras.get("data") : null);
                    if (selectedBitmap != null) {
                        imgPlant.setImageBitmap(selectedBitmap);
                        txtResult.setText(getString(R.string.capture_success));
                    }
                }
            }
    );

    public PlantDoctorFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_plant_doctor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        showAiDisclaimer();

        imgPlant = view.findViewById(R.id.imgPlant);
        txtResult = view.findViewById(R.id.txtResult);
        progressBar = view.findViewById(R.id.progressBar);
        btnCapture = view.findViewById(R.id.btnCapture);
        btnAnalyze = view.findViewById(R.id.btnAnalyze);

        btnCapture.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                cameraLauncher.launch(takePictureIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), getString(R.string.camera_error_msg, e.getMessage()), Toast.LENGTH_SHORT).show();
            }
        });

        btnAnalyze.setOnClickListener(v -> {
            if (selectedBitmap == null) {
                Toast.makeText(getContext(), getString(R.string.capture_first), Toast.LENGTH_SHORT).show();
                return;
            }
            analyzeImage(selectedBitmap);
        });
    }

    private void analyzeImage(Bitmap bitmap) {
        progressBar.setVisibility(View.VISIBLE);
        btnAnalyze.setEnabled(false);
        btnCapture.setEnabled(false);
        txtResult.setText(getString(R.string.analyzing_msg));

        new Thread(() -> {
            try {
                OpenRouterManager manager = new OpenRouterManager();
                String result = manager.analyzePlant(getContext(), bitmap);
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        btnAnalyze.setEnabled(true);
                        btnCapture.setEnabled(true);
                        txtResult.setText(result);
                    });
                }
            } catch (Exception e) {
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        btnAnalyze.setEnabled(true);
                        btnCapture.setEnabled(true);
                        txtResult.setText(getString(R.string.analysis_error_msg, e.getMessage()));
                    });
                }
            }
        }).start();
    }

    private void showAiDisclaimer() {
        if (getContext() != null) {
            android.content.SharedPreferences prefs = getContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE);
            if (!prefs.getBoolean("ai_disclaimer_shown", false)) {
                new androidx.appcompat.app.AlertDialog.Builder(getContext())
                        .setTitle(R.string.ai_disclaimer_title)
                        .setMessage(R.string.ai_disclaimer_msg)
                        .setPositiveButton(R.string.understand_btn, (dialog, which) -> {
                            prefs.edit().putBoolean("ai_disclaimer_shown", true).apply();
                        })
                        .setCancelable(false)
                        .show();
            }
        }
    }
}
