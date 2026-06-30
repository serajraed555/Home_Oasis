package com.example.homeoasis;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class fragmentplantdoctor extends Fragment {

    private ImageView ivPlantSelected;
    private Button btnCapture, btnAnalyze;
    private ProgressBar progressBar;
    private CardView cardResult;
    private TextView tvDiagnosticResult;
    private Bitmap plantBitmap;

    // المفتاح المجاني الخاص بك - يعمل مع Gemini API
    private final String GEMINI_API_KEY = "AQ.Ab8RN6LUrwD5Uwar-OgvK-Hz1XPIc_pQZub_IS4EcYja--2Jpg";

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    plantBitmap = (Bitmap) extras.get("data");

                    if (plantBitmap != null) {
                        ivPlantSelected.setPadding(0, 0, 0, 0);
                        ivPlantSelected.setImageBitmap(plantBitmap);
                        btnAnalyze.setVisibility(View.VISIBLE);
                        cardResult.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(getContext(), "لم يتم التقاط صورة", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle bundle) {
        View view = inflater.inflate(R.layout.fragment_fragmentplantdoctor, container, false);

        ivPlantSelected = view.findViewById(R.id.ivPlantSelected);
        btnCapture = view.findViewById(R.id.btnCapture);
        btnAnalyze = view.findViewById(R.id.btnAnalyze);
        progressBar = view.findViewById(R.id.progressBar);
        cardResult = view.findViewById(R.id.cardResult);
        tvDiagnosticResult = view.findViewById(R.id.tvDiagnosticResult);

        btnCapture.setOnClickListener(v -> {
            try {
                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                cameraLauncher.launch(cameraIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "تعذر فتح الكاميرا", Toast.LENGTH_LONG).show();
            }
        });

        btnAnalyze.setOnClickListener(v -> {
            if (plantBitmap != null) {
                startAnalysisViaGemini();
            } else {
                Toast.makeText(getContext(), "يرجى التقاط صورة أولاً", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void startAnalysisViaGemini() {
        if (getActivity() == null) return;

        progressBar.setVisibility(View.VISIBLE);
        btnAnalyze.setEnabled(false);
        cardResult.setVisibility(View.GONE);

        String base64Image = convertBitmapToBase64(plantBitmap);

        try {
            // بناء هيكل الطلب الصحيح والمضمون لنسخة v1
            JSONObject root = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();

            // 1. النص
            JSONObject textPart = new JSONObject();
            textPart.put("text", "أنت طبيب نباتات خبير. قم بتحليل الصورة المرفقة وشخص الحالة بدقة مع ذكر العلاج المقترح باللغة العربية.");
            parts.put(textPart);

            // 2. الصورة (يجب استخدام snake_case هنا لضمان قبول الطلب)
            JSONObject imagePart = new JSONObject();
            JSONObject inlineData = new JSONObject();
            inlineData.put("mime_type", "image/jpeg");
            inlineData.put("data", base64Image);
            imagePart.put("inline_data", inlineData);
            parts.put(imagePart);

            content.put("parts", parts);
            contents.put(content);
            root.put("contents", contents);

            OkHttpClient client = new OkHttpClient();
            MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(mediaType, root.toString());

            // استخدام الرابط المستقر v1 الذي يتوافق مع مفتاحك
            String url = "https://generativelanguage.googleapis.com/v1/models/gemini-1.5-flash:generateContent?key=" + GEMINI_API_KEY;

            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    runOnUiThread(() -> {
                        stopLoading();
                        Toast.makeText(getContext(), "خطأ في الشبكة: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    final String jsonResponse = response.body() != null ? response.body().string() : "";
                    final int code = response.code();

                    runOnUiThread(() -> {
                        stopLoading();
                        if (response.isSuccessful() && !jsonResponse.isEmpty()) {
                            try {
                                JSONObject jsonObject = new JSONObject(jsonResponse);
                                String aiText = jsonObject.getJSONArray("candidates")
                                        .getJSONObject(0)
                                        .getJSONObject("content")
                                        .getJSONArray("parts")
                                        .getJSONObject(0)
                                        .getString("text");

                                cardResult.setVisibility(View.VISIBLE);
                                tvDiagnosticResult.setText(aiText.trim());

                            } catch (Exception e) {
                                Toast.makeText(getContext(), "خطأ في معالجة الاستجابة", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // عرض رسالة الخطأ لتشخيص أي مشكلة مفاجئة
                            Toast.makeText(getContext(), "خطأ " + code + ": " + jsonResponse, Toast.LENGTH_LONG).show();
                        }
                    });
                }
            });

        } catch (Exception e) {
            stopLoading();
            Toast.makeText(getContext(), "خطأ في بناء الطلب", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopLoading() {
        if (getActivity() == null) return;
        progressBar.setVisibility(View.GONE);
        btnAnalyze.setEnabled(true);
        btnAnalyze.setVisibility(plantBitmap != null ? View.VISIBLE : View.GONE);
    }

    private void runOnUiThread(Runnable runnable) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(runnable);
        }
    }

    private String convertBitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) return "";
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.NO_WRAP);
    }
}
