package com.example.homeoasis;

import android.graphics.Bitmap;

import org.json.JSONArray;
import org.json.JSONObject;


import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class OpenRouterManager {

    private static final String API_KEY = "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";

    public String analyzePlant(Bitmap bitmap) {
        try {
            String base64Image = bitmapToBase64(bitmap);

            JSONObject message = new JSONObject();
            message.put("role", "user");

            JSONObject content = new JSONObject();
            content.put("type", "text");
            content.put("text",
                    "أنت خبير محترف في تشخيص أمراض النباتات. حلل الصورة المرفقة بدقة وأجبني بصيغة JSON فقط (بدون ماركداون أو كلمات إضافية خارج الأقواس).\n" +
                            "إذا لم تكن الصورة لنبات، اجعل قيمة isPlant تساوي false.\n" +
                            "إذا كانت نباتاً، املأ البيانات باللغة العربية الفصحى وبشكل مفصل، ولا تستخدم كلمة Unknown أبداً بل اكتب تقديرك الذكي للحالة.\n" +
                            "البنية المطلوبة للـ JSON:\n" +
                            "{\n" +
                            "  \"isPlant\": true أو false,\n" +
                            "  \"plantName\": \"اسم النبتة المكتشفة\",\n" +
                            "  \"health\": \"وصف دقيق ومختصر لصحتها العامة (مثل: ممتازة، تعاني من ذبول، نقص إضاءة)\",\n" +
                            "  \"disease\": \"اسم المرض أو المشكلة المكتشفة (أو 'سليمة وخالية من الأمراض')\",\n" +
                            "  \"treatment\": \"نصائح تفصيلية للعناية بها أو طرق العلاج المقترحة\"\n" +
                            "}"
            );

            JSONObject image = new JSONObject();
            image.put("type", "image_url");

            JSONObject imageUrlObj = new JSONObject();
            imageUrlObj.put("url", "data:image/jpeg;base64," + base64Image);
            image.put("image_url", imageUrlObj);

            // استخدام JSONArray بدلاً من مصفوفة جافا عادية
            JSONArray contentArray = new JSONArray();
            contentArray.put(content);
            contentArray.put(image);
            message.put("content", contentArray);

            // استخدام JSONArray للرسائل أيضاً
            JSONArray messagesArray = new JSONArray();
            messagesArray.put(message);

            JSONObject body = new JSONObject();
            body.put("model", "openai/gpt-4o-mini");
            body.put("messages", messagesArray);

            URL url = new URL("https://openrouter.ai/api/v1/chat/completions");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            OutputStream os = conn.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.flush();
            os.close();

            // قراءة الرد في حال النجاح أو الفشل لمعرفة السبب الدقيق
            int status = conn.getResponseCode();
            InputStreamReader reader;
            if (status >= 200 && status < 300) {
                reader = new InputStreamReader(conn.getInputStream());
            } else {
                reader = new InputStreamReader(conn.getErrorStream());
                // إذا رجع السيرفر خطأ (مثلاً 401 بسبب الكي)، سيطبع السبب هنا
            }

            StringBuilder response = new StringBuilder();
            int c;
            while ((c = reader.read()) != -1) {
                response.append((char) c);
            }
            reader.close();

            if (status != 200) {
                return "Server Error: " + response.toString();
            }

            JSONObject json = new JSONObject(response.toString());
            String text = json
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            return parseResponse(text);

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private String parseResponse(String text) {
        try {
            // 1. تنظيف النص من علامات الماركداون إذا كانت موجودة
            if (text.contains("```json")) {
                text = text.substring(text.indexOf("```json") + 7);
                text = text.substring(0, text.lastIndexOf("```"));
            } else if (text.contains("```")) {
                text = text.substring(text.indexOf("```") + 3);
                text = text.substring(0, text.lastIndexOf("```"));
            }
            text = text.trim(); // إزالة الفراغات الزائدة

            // 2. تحويل النص النظيف إلى JSON
            JSONObject json = new JSONObject(text);

            if (!json.getBoolean("isPlant")) {
                return "❌ ليست نبات";
            }

            return "🌱 اسم النبات: " + json.getString("plantName") + "\n" +
                    "🩺 الحالة الصحية: " + json.getString("health") + "\n" +
                    "🦠 المرض: " + json.getString("disease") + "\n" +
                    "💊 العلاج المقترح: " + json.getString("treatment");

        } catch (Exception e) {
            // في حال استمر الخطأ، سيطبع لك تفاصيل المشكلة بدقة بدلاً من الرسالة العامة
            return "❌ خطأ في القراءة: " + e.getMessage();
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
        return android.util.Base64.encodeToString(stream.toByteArray(), android.util.Base64.NO_WRAP);
    }
}
