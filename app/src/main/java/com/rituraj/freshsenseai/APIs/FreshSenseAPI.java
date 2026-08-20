package com.rituraj.freshsenseai.APIs;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class FreshSenseAPI {
    public static String URL = "https://fresh-sense-ai-api-1.onrender.com/predict";
    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    public interface PredictionCallback {
        void onSuccess(String responseBody);

        void onError(String error);
    }

    public static void predictFruit(double ethanol, double co2, double voc, double temp, double humidity, int daysPassed, String fruitType, String storageType, double weight, double colorScore, PredictionCallback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("ethanol", ethanol);
            json.put("co2", co2);
            json.put("voc", voc);
            json.put("temp", temp);
            json.put("humidity", humidity);
            json.put("days_passed", daysPassed);
            json.put("fruit_type", fruitType);
            json.put("storage_type", storageType);
            json.put("weight", weight);
            json.put("color_score", colorScore);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(URL)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.body() != null) {
                        String result = response.body().string();
                        callback.onSuccess(result);
                    } else {
                        callback.onError("Empty response from server");
                    }
                }
            });
        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }

    public static void predictVeg(double ethanol, double co2, double voc, double temp, double humidity, int daysPassed, String fruitType, String storageType, double weight, double colorScore, PredictionCallback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("ethanol", ethanol);
            json.put("sulphide", co2);
            json.put("temp", temp);
            json.put("humidity", humidity);
            json.put("days_passed", daysPassed);
            json.put("fruit_type", fruitType);
            json.put("storage_type", storageType);
            json.put("weight", weight);
            json.put("color_score", colorScore);

            RequestBody body = RequestBody.create(json.toString(), JSON);
            Request request = new Request.Builder()
                    .url(URL)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.body() != null) {
                        String result = response.body().string();
                        callback.onSuccess(result);
                    } else {
                        callback.onError("Empty response from server");
                    }
                }
            });
        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }
}
