package com.example.handyhire;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AIChatService {

    private static final String TAG = "AIChatService";

    // ==========================================
    // PASTE YOUR NEW GEMINI API KEY HERE
    // Get it from: https://aistudio.google.com/app/apikey
    // ==========================================
    private static final String GEMINI_API_KEY = "AIzaSyD8aYS2O7liSayDqMpnrEq8ZbCGawnTYPs";
    // ==========================================

    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="
                    + GEMINI_API_KEY;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onResponse(String response);
        void onError(String error);
    }

    public void sendMessage(List<AIMessageModel> conversationHistory, Callback callback) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(API_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(20000);
                conn.setReadTimeout(20000);

                String jsonBody = buildGeminiBody(conversationHistory);

                OutputStream os = conn.getOutputStream();
                os.write(jsonBody.getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                InputStream is = (responseCode >= 200 && responseCode < 300)
                        ? conn.getInputStream() : conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();

                Log.d(TAG, "Response code: " + responseCode);
                Log.d(TAG, "Body: " + sb.toString());

                if (responseCode >= 200 && responseCode < 300) {
                    String aiResponse = parseGeminiResponse(sb.toString());
                    mainHandler.post(() -> callback.onResponse(aiResponse));
                } else {
                    mainHandler.post(() -> callback.onError("API Error " + responseCode + ": " + sb.toString()));
                }
            } catch (Exception e) {
                Log.e(TAG, "Network error", e);
                mainHandler.post(() -> callback.onError(e.getClass().getSimpleName() + ": " + e.getMessage()));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private String buildGeminiBody(List<AIMessageModel> history) throws Exception {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are HandyHire Support. Help with jobs, hiring, chat, and account issues. Keep answers short and friendly.\n\n");
        for (AIMessageModel msg : history) {
            String prefix = msg.getType() == AIMessageModel.TYPE_USER ? "User: " : "Assistant: ";
            prompt.append(prefix).append(msg.getMessage()).append("\n");
        }
        JSONObject part = new JSONObject();
        part.put("text", prompt.toString());
        JSONArray parts = new JSONArray();
        parts.put(part);
        JSONObject content = new JSONObject();
        content.put("parts", parts);
        JSONArray contents = new JSONArray();
        contents.put(content);
        JSONObject root = new JSONObject();
        root.put("contents", contents);
        return root.toString();
    }

    private String parseGeminiResponse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray candidates = root.getJSONArray("candidates");
        JSONObject content = candidates.getJSONObject(0).getJSONObject("content");
        JSONArray parts = content.getJSONArray("parts");
        return parts.getJSONObject(0).getString("text").trim();
    }
}