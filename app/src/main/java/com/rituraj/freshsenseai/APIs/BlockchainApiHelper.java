package com.rituraj.freshsenseai.APIs;

import com.rituraj.freshsenseai.model.ScanResult;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class BlockchainApiHelper {
    private static final String BASE_URL = "https://blockchainapi-2.onrender.com";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final OkHttpClient client = new OkHttpClient();

    public interface ApiCallback {
        void onSuccess(String responseBody);

        void onError(String errorMessage);
    }

    public static String createJsonData(ScanResult scanResult) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("fruitName", scanResult.getFruitName());
            jsonObject.put("appPackage", "com.rituraj.freshsenseai");
            jsonObject.put("freshnessScore", scanResult.getFreshnessScore());
            jsonObject.put("status", scanResult.getStatus());
            jsonObject.put("scanTime", scanResult.getScanTime());
            return jsonObject.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }

    public void storeFruitData(String json, ApiCallback callback) {
        try {
            RequestBody body = RequestBody.create(json.toString(), JSON);

            Request request = new Request.Builder()
                    .url(BASE_URL + "/store-data")
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.body() == null) {
                        callback.onError("Empty response from server");
                        return;
                    }

                    String responseData = response.body().string();

                    if (response.isSuccessful()) {
                        callback.onSuccess(responseData);
                    } else {
                        callback.onError("Server error: " + response.code() + " " + responseData);
                    }
                }
            });

        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }
}