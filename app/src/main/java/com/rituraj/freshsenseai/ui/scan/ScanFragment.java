package com.rituraj.freshsenseai.ui.scan;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.rituraj.freshsenseai.APIs.BlockchainApiHelper;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.model.LanguageModel;
import com.rituraj.freshsenseai.model.MlInput;
import com.rituraj.freshsenseai.model.ScanResult;
import com.rituraj.freshsenseai.model.SensorData;
import com.rituraj.freshsenseai.APIs.FreshSenseAPI;
import com.rituraj.freshsenseai.translationLanguage.LanguageManager;
import com.rituraj.freshsenseai.ui.scanResult.ScanResultActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ScanFragment extends Fragment {
    private FirebaseDatabase database;
    private DatabaseReference reference;
    private FirebaseAuth auth;
    private String userId;
    private ProgressDialog progressDialog;
    private ScanViewModel mViewModel;
    private ValueEventListener sensorDataListener;

    // ========== STEP 1: SENSOR DATA VIEWS ==========
    private CardView sensorDataCard;
    private TextView tvEthyleneValue, tvCO2Value, tvSulphidesValue;
    private TextView tvTemperature, tvHumidity, tvVOCValue;
    private ProgressBar ethyleneProgress, co2Progress, vocProgress, sulphidesProgress;
    private CardView vocCard;
    private Button btnConnectSensors;
    private TextView tvEthyleneStatus, tvCO2Status, tvTempStatus, tvHumidityStatus, tvConnectionStatus, fruitType;
    private MaterialButton buttonAnalyzeResult;
    private Spinner spinnerFruitNames, spinnerStorageNames, spinnerDaysPassed;
    private EditText editTextFruitWeight;
    private Button selectFruitButton, selectVegButton;
    private LinearLayout showEthanolBox, showSulpdesBox, oragnicBox;

    // ========== STEP 2: PHOTO UPLOAD VIEWS ==========
    private CardView cameraCard, galleryCard;
    private ImageView previewImage;
    private TextView tvPreviewHint;
    private View connectionIndicator;

    // ========== SENSOR DATA ==========
    private SensorData sensorData;

    // ========== PHOTO DATA ==========
    private Bitmap capturedImage;
    private static final int CAMERA_REQUEST_CODE = 100;
    private static final int GALLERY_REQUEST_CODE = 101;
    private static final int PERMISSION_REQUEST_CODE = 102;
    private int[] weights = {150, 110, 900, 130, 75, 2};
    private float ethanol, co2, temp, humidity, sulphides;
    private String storageType, fruitName;
    private int daysPassed;
    private float colorScore, weight, acetyleneIndex;
    private Boolean isConnect = false;
    private CountDownTimer countDownTimer;
    private long lastUpdateTime = 0;
    private boolean isVeg = false;
    private String fruitNature;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_scan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(ScanViewModel.class);

        initViews(view);
        getSensorData();
        animateViews();
        translationViews(view);
    }

    private void initViews(View view) {
        database = FirebaseDatabase.getInstance();
        reference = database.getReference();
        auth = FirebaseAuth.getInstance();
        userId = auth.getCurrentUser().getUid();
        progressDialog = new ProgressDialog(requireActivity());
        progressDialog.setTitle("Analysis in progress...");
        progressDialog.setMessage("Analysis in progress...");
        progressDialog.setCancelable(false);

        // ========== STEP 1: Sensor Views ==========
        sensorDataCard = view.findViewById(R.id.sensorDataCard);
        btnConnectSensors = view.findViewById(R.id.btnConnectSensors);

        selectFruitButton = view.findViewById(R.id.selectFruitButton);
        selectVegButton = view.findViewById(R.id.selectVegButton);

        showEthanolBox = view.findViewById(R.id.showEthanolBox);
        showSulpdesBox = view.findViewById(R.id.showSulpdesBox);
        oragnicBox = view.findViewById(R.id.oragnicBox);

        tvEthyleneValue = view.findViewById(R.id.tvEthyleneValue);
        tvCO2Value = view.findViewById(R.id.tvCO2Value);
        tvSulphidesValue = view.findViewById(R.id.tvSulphidesValue);
        tvTemperature = view.findViewById(R.id.tvTemperature);
        tvHumidity = view.findViewById(R.id.tvHumidity);
        tvVOCValue = view.findViewById(R.id.tvVOCValue);
        fruitType = view.findViewById(R.id.fruitType);

        ethyleneProgress = view.findViewById(R.id.ethyleneProgress);
        co2Progress = view.findViewById(R.id.co2Progress);
        sulphidesProgress = view.findViewById(R.id.sulphidesProgress);
        vocProgress = view.findViewById(R.id.vocProgress);
        vocCard = view.findViewById(R.id.vocCard);

        spinnerFruitNames = view.findViewById(R.id.spinnerFruitNames);
        spinnerStorageNames = view.findViewById(R.id.spinnerStorageNames);
        spinnerDaysPassed = view.findViewById(R.id.spinnerDaysPassed);
        editTextFruitWeight = view.findViewById(R.id.editTextFruitWeight);

        tvEthyleneStatus = view.findViewById(R.id.tvEthyleneStatus);
        tvCO2Status = view.findViewById(R.id.tvCO2Status);
        tvTempStatus = view.findViewById(R.id.tvTempStatus);
        tvHumidityStatus = view.findViewById(R.id.tvHumidityStatus);
        tvConnectionStatus = view.findViewById(R.id.tvConnectionStatus);

        // ========== STEP 2: Photo Upload Views ==========
        cameraCard = view.findViewById(R.id.cameraCard);
        galleryCard = view.findViewById(R.id.galleryCard);
        previewImage = view.findViewById(R.id.previewImage);
        tvPreviewHint = view.findViewById(R.id.tvPreviewHint);
        connectionIndicator = view.findViewById(R.id.connectionIndicator);

        buttonAnalyzeResult = view.findViewById(R.id.buttonAnalyzeResult);

        // Set VOC card invisible initially
        vocCard.setVisibility(View.GONE);

        cameraCard.setOnClickListener(v -> openCamera());
        galleryCard.setOnClickListener(v -> openGallery());
        clicksBtn();
    }

    private void clicksBtn() {
        selectFruitButton.setOnClickListener((v) -> {
            selectFruitButton.setBackgroundTintList(getResources().getColorStateList(R.color.fresh_green));
            selectVegButton.setBackgroundTintList(getResources().getColorStateList(R.color.overripe_red));
            showEthanolBox.setVisibility(View.VISIBLE);
            showSulpdesBox.setVisibility(View.GONE);
//            oragnicBox.setVisibility(View.VISIBLE);
            isVeg = false;
        });
        selectVegButton.setOnClickListener((v) -> {
            selectVegButton.setBackgroundTintList(getResources().getColorStateList(R.color.fresh_green));
            selectFruitButton.setBackgroundTintList(getResources().getColorStateList(R.color.overripe_red));
            showEthanolBox.setVisibility(View.GONE);
//            showSulpdesBox.setVisibility(View.VISIBLE);
            oragnicBox.setVisibility(View.GONE);
            isVeg = true;
        });
        btnConnectSensors.setOnClickListener((v) -> {
            if (isConnect)
                Toast.makeText(requireContext(), "Already Connected", Toast.LENGTH_SHORT).show();
            else {
                Toast.makeText(requireContext(), "Connect Sensors", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(requireContext(), QrScannerActivity.class));
            }
        });
        spinnerFruitNames.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                editTextFruitWeight.setText(String.valueOf(weights[i]));
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        buttonAnalyzeResult.setOnClickListener((v) -> {
            try {
                ethanol = Float.parseFloat(tvEthyleneValue.getText().toString());
                co2 = Float.parseFloat(tvCO2Value.getText().toString());
                temp = sensorData.getTemp();
                humidity = sensorData.getHumidity();
                sulphides = sensorData.getSulphide();
                storageType = spinnerStorageNames.getSelectedItem().toString();
                fruitName = spinnerFruitNames.getSelectedItem().toString();
                daysPassed = Integer.parseInt(spinnerDaysPassed.getSelectedItem().toString());
                weight = Float.parseFloat(editTextFruitWeight.getText().toString());
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Error : " + e.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }
            if (ethanol == 0 || co2 == 0 || temp == 0 || humidity == 0 || storageType == null || fruitName == null || weight == 0 || capturedImage == null) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            } else {
                if (!isVeg) {
                    MlInput mlInput = new MlInput(ethanol, co2, temp, humidity, storageType, fruitName, daysPassed, colorScore, weight);
                    mlResultRequest(mlInput);
                } else {
                    MlInput mlInput = new MlInput(ethanol, sulphides, co2, temp, humidity, storageType, fruitName, daysPassed, colorScore, weight);
                    mlVegResultRequest(mlInput);
                }
            }
        });
    }

    private void mlResultRequest(MlInput mlInput) {
        progressDialog.show();
        FreshSenseAPI.URL = "https://fresh-sense-ai-api-1.onrender.com/predict";
        FreshSenseAPI.predictFruit(mlInput.getEthanol(), mlInput.getCo2(), 100, mlInput.getTemp(), mlInput.getHumidity(), mlInput.getDaysPassed(), mlInput.getFruitName(), mlInput.getStorageType(), mlInput.getWeight(), mlInput.getColorScore(), new FreshSenseAPI.PredictionCallback() {
            @Override
            public void onSuccess(String responseBody) {
                requireActivity().runOnUiThread(() -> {
                    progressDialog.dismiss();
                    try {
                        org.json.JSONObject obj = new org.json.JSONObject(responseBody);
                        int freshness = obj.getInt("freshness");
                        float remainingDays = (float) obj.getDouble("remaining_days");
                        remainingDays = Math.round(remainingDays * 100f) / 100f;
                        String status = obj.getString("status");
                        long timestamp = System.currentTimeMillis();
                        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                        ScanResult scanResult = new ScanResult(fruitName, freshness, status, date, remainingDays);
                        database.getReference().child("ScanResults").child(userId).child(String.valueOf(timestamp)).setValue(scanResult);
                        Toast.makeText(requireContext(), "Success", Toast.LENGTH_SHORT).show();


                        OkHttpClient client = new OkHttpClient();
                        String batchId = scanResult.getScanResultId();
                        if (batchId == null || batchId.trim().isEmpty()) {
                            batchId = String.valueOf(System.currentTimeMillis());
                        }
                        String freshnessLevel = scanResult.getStatus();
                        if (freshnessLevel == null) {
                            freshnessLevel = "Medium";
                        } else {
                            freshnessLevel = freshnessLevel.trim();

                            if (freshnessLevel.equalsIgnoreCase("fresh")) {
                                freshnessLevel = "Fresh";
                            } else if (freshnessLevel.equalsIgnoreCase("medium")) {
                                freshnessLevel = "Medium";
                            } else if (freshnessLevel.equalsIgnoreCase("spoiled")) {
                                freshnessLevel = "Spoiled";
                            } else {
                                freshnessLevel = "Medium";
                            }
                        }
                        JSONObject json = new JSONObject();
                        try {
                            json.put("batch_id", batchId);
                            json.put("fruit_type", scanResult.getFruitName() != null ? scanResult.getFruitName() : "Unknown");
                            json.put("freshness_level", freshnessLevel);
                            json.put("co2_ppm", sensorData.getCo2());
                            json.put("ethanol_ppm", sensorData.getEthanol());
                            json.put("ammonia_ppm", sensorData.getSulphide());
                            json.put("temperature_c", sensorData.getTemp());
                            json.put("humidity_pct", sensorData.getHumidity());
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        Log.d("REQUEST_JSON", json.toString());
                        RequestBody body = RequestBody.create(
                                json.toString(),
                                MediaType.parse("application/json")
                        );
                        Request request = new Request.Builder()
                                .url("https://freshness-blockchain-api.onrender.com/store")
                                .post(body)
                                .addHeader("Content-Type", "application/json")
                                .build();
                        client.newCall(request).enqueue(new Callback() {
                            @Override
                            public void onFailure(Call call, IOException e) {
                                Log.e("API", "Request Failed: " + e.getMessage());
                            }

                            @Override
                            public void onResponse(Call call, Response response) throws IOException {
                                if (response.body() == null) {
                                    Log.e("API", "Empty response body");
                                    return;
                                }
                                String res = response.body().string();
                                Log.d("API_RESPONSE", res);
                                if (!response.isSuccessful()) {
                                    Log.e("API", "Server Error: " + response.code() + " " + res);
                                    return;
                                }
                                try {
                                    JSONObject obj = new JSONObject(res);
                                    String txId = obj.optString("tx_id", "");
                                    String explorerUrl = obj.optString("explorer_url", "");
                                    if (!txId.isEmpty()) {
                                        database.getReference().child("ScanResults").child(userId).child(String.valueOf(timestamp)).child("hash").setValue(txId);
                                        database.getReference().child("ScanResults").child(userId).child(String.valueOf(timestamp)).child("explorer_url").setValue(explorerUrl);
                                        Log.d("API", "TX ID: " + txId);
                                    } else {
                                        Log.e("API", "tx_id not found");
                                    }
                                } catch (JSONException e) {
                                    Log.e("API", "JSON Parse Error: " + e.getMessage());
                                }
                            }
                        });
                        gotoResultPage(freshness, remainingDays, status, date);
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Parse Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Log.e("API_ERROR", error);
                    Toast.makeText(requireContext(), "Error: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void mlVegResultRequest(MlInput mlInput) {
        progressDialog.show();
        FreshSenseAPI.URL = "https://freshsenseai-veg-1.onrender.com/predict";
        FreshSenseAPI.predictVeg(mlInput.getEthanol(), mlInput.getSulphides(), 100, mlInput.getTemp(), mlInput.getHumidity(), mlInput.getDaysPassed(), mlInput.getFruitName(), mlInput.getStorageType(), mlInput.getWeight(), mlInput.getColorScore(), new FreshSenseAPI.PredictionCallback() {
            @Override
            public void onSuccess(String responseBody) {
                requireActivity().runOnUiThread(() -> {
                    progressDialog.dismiss();
                    try {
                        org.json.JSONObject obj = new org.json.JSONObject(responseBody);
                        int freshness = obj.getInt("freshness");
                        float remainingDays = (float) obj.getDouble("remaining_days");
                        remainingDays = Math.round(remainingDays * 100f) / 100f;
                        String status = obj.getString("status");
                        long timestamp = System.currentTimeMillis();
                        String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                        ScanResult scanResult = new ScanResult(fruitName, freshness, status, date, remainingDays);
                        database.getReference().child("ScanResults").child(userId).child(String.valueOf(timestamp)).setValue(scanResult);
                        Toast.makeText(requireContext(), "Success", Toast.LENGTH_SHORT).show();
                        gotoResultPage(freshness, remainingDays, status, date);
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Parse Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Log.e("API_ERROR", error);
                    Toast.makeText(requireContext(), "Error: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void gotoResultPage(float freshness, float remainingDays, String status, String date) {
        Intent intent = new Intent(getContext(), ScanResultActivity.class);
        intent.putExtra("fruitName", fruitName);
        intent.putExtra("freshnessScore", freshness + "");
        intent.putExtra("remainingDays", remainingDays + "");
        intent.putExtra("status", status);
        intent.putExtra("ethanol", ethanol + "");
        intent.putExtra("co2", co2 + "");
        intent.putExtra("temp", temp + "");
        intent.putExtra("humidity", humidity + "");
        intent.putExtra("date", date);
        intent.putExtra("fruitNature", fruitNature);
        startActivity(intent);
        requireActivity().getSupportFragmentManager().popBackStack();
    }

    private String getDeviceId() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        String deviceId = prefs.getString("DEVICE_ID", null);
        return deviceId;
    }

    private void getSensorData() {
        String deviceId = getDeviceId();
        if (deviceId == null) {
            isConnect = false;
            Toast.makeText(getContext(), "No device saved", Toast.LENGTH_SHORT).show();
            return;
        }
        isConnect = true;
        btnConnectSensors.setText(String.valueOf("Connected"));
        btnConnectSensors.setBackgroundTintList(getResources().getColorStateList(R.color.fresh_green));

        reference = database.getReference().child("SensorDevices").child(deviceId).child("Fruit");
        reference.keepSynced(true);
        sensorDataListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(requireContext(), "Decive ID : " + deviceId + " is not exist", Toast.LENGTH_SHORT).show();
                    showInactive();
                    return;
                }
                sensorData = snapshot.getValue(SensorData.class);
                if (sensorData != null) {
                    if (lastUpdateTime == 0) showInactive();
                    lastUpdateTime = System.currentTimeMillis();
                    updateSensorUI();
                    restartTimer();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showInactive();
            }
        };
        reference.addValueEventListener(sensorDataListener);
    }

    private void timingSetting() {
        int totalMillis = 6 * 1000;
        countDownTimer = new CountDownTimer(totalMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long now = System.currentTimeMillis();
                showActive();
            }

            @Override
            public void onFinish() {
                if (countDownTimer != null) countDownTimer.cancel();
                showInactive();
            }
        }.start();
    }

    private void restartTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        timingSetting();
    }

    private void showActive() {
        connectionIndicator.setBackgroundResource(R.drawable.sensor_indicator_on);
        tvConnectionStatus.setText("Active");
        tvConnectionStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.fresh_green));
    }

    private void showInactive() {
        connectionIndicator.setBackgroundResource(R.drawable.sensor_indicator_off);
        tvConnectionStatus.setText("Inactive");
        tvConnectionStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.overripe_red));
    }

    private void updateSensorUI() {
        // MQ-3 Ethylene/Ethanol
        float ethylene = sensorData.getEthanol();
        tvEthyleneValue.setText(String.format("%.1f", ethylene));
        ethyleneProgress.setProgress((int) ethylene);

        float sulphides = sensorData.getSulphide();
        tvSulphidesValue.setText(String.format("%.1f", sulphides));
        sulphidesProgress.setProgress((int) sulphides);

        // MQ-135 CO2
        float co2 = sensorData.getCo2();
        tvCO2Value.setText(String.format("%.1f", co2));
        co2Progress.setProgress((int) co2);

        // DHT22 Temperature
        float temp = sensorData.getTemp();
        tvTemperature.setText(String.format("%.1f°C", temp));

        // DHT22 Humidity
        float humidity = sensorData.getHumidity();
        tvHumidity.setText(String.format("%.0f%%", humidity));

        fruitNature = sensorData.getFruitType();
        acetyleneIndex = sensorData.getAcetyleneIndex();
        fruitType.setText(String.valueOf("acetyleneIndex : " + acetyleneIndex));

        // BME680 VOC
        float voc = sensorData.getMq135();
        if (voc > 0) {
            tvVOCValue.setText(String.format("%.0f", voc));
            vocProgress.setProgress((int) voc);
        }

        // Update colors based on values
        updateSensorColors(ethylene, co2, temp, humidity);
    }

    private void updateSensorColors(float ethylene, float co2, float temp, float humidity) {
        // Ethylene color
        int ethyleneColor;
        String ethyleneStatus;
        if (ethylene < 12) {
            ethyleneColor = getResources().getColor(R.color.fresh_green);
            ethyleneStatus = "Normal";
        } else if (ethylene < 25) {
            ethyleneColor = getResources().getColor(R.color.ripe_orange);
            ethyleneStatus = "Elevated";
        } else {
            ethyleneColor = getResources().getColor(R.color.overripe_red);
            ethyleneStatus = "High - Ripening";
        }
        tvEthyleneValue.setTextColor(ethyleneColor);
        tvEthyleneStatus.setText(ethyleneStatus);
        tvEthyleneStatus.setTextColor(ethyleneColor);

        // CO2 color
        int co2Color;
        String co2Status;
        if (co2 < 450) {
            co2Color = getResources().getColor(R.color.fresh_green);
            co2Status = "Normal";
        } else if (co2 < 700) {
            co2Color = getResources().getColor(R.color.ripe_orange);
            co2Status = "Elevated";
        } else {
            co2Color = getResources().getColor(R.color.overripe_red);
            co2Status = "High";
        }
        tvCO2Value.setTextColor(co2Color);
        tvCO2Status.setText(co2Status);
        tvCO2Status.setTextColor(co2Color);

        // Temperature color
        int tempColor;
        String tempStatus;
        if (temp < 24) {
            tempColor = getResources().getColor(R.color.fresh_green);
            tempStatus = "Cool";
        } else if (temp < 28) {
            tempColor = getResources().getColor(R.color.ripe_orange);
            tempStatus = "Optimal";
        } else {
            tempColor = getResources().getColor(R.color.overripe_red);
            tempStatus = "Warm";
        }
        tvTemperature.setTextColor(tempColor);
        tvTempStatus.setText(tempStatus);
        tvTempStatus.setTextColor(tempColor);

        // Humidity color
        int humidityColor;
        String humidityStatus;
        if (humidity < 65) {
            humidityColor = getResources().getColor(R.color.fresh_green);
            humidityStatus = "Good";
        } else if (humidity < 75) {
            humidityColor = getResources().getColor(R.color.ripe_orange);
            humidityStatus = "Moderate";
        } else {
            humidityColor = getResources().getColor(R.color.overripe_red);
            humidityStatus = "High";
        }
        tvHumidity.setTextColor(humidityColor);
        tvHumidityStatus.setText(humidityStatus);
        tvHumidityStatus.setTextColor(humidityColor);
    }

    // ========== PHOTO UPLOAD METHODS ==========
    private void openCamera() {
        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CODE);
            return;
        }

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivityForResult(intent, CAMERA_REQUEST_CODE);
        } else {
            Toast.makeText(getContext(), "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, GALLERY_REQUEST_CODE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == getActivity().RESULT_OK && data != null) {
            if (requestCode == CAMERA_REQUEST_CODE) {
                capturedImage = (Bitmap) data.getExtras().get("data");
                previewImage.setImageBitmap(capturedImage);
                colorScore = calculateColorScore(capturedImage);
                tvPreviewHint.setVisibility(View.GONE);
                previewImage.setVisibility(View.VISIBLE);
            } else if (requestCode == GALLERY_REQUEST_CODE) {
                Uri selectedImage = data.getData();
                try {
                    capturedImage = MediaStore.Images.Media.getBitmap(getActivity().getContentResolver(), selectedImage);
                    colorScore = calculateColorScore(capturedImage);
                    previewImage.setImageBitmap(capturedImage);
                    tvPreviewHint.setVisibility(View.GONE);
                    previewImage.setVisibility(View.VISIBLE);
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    public float calculateColorScore(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float totalSaturation = 0;
        float totalBrightness = 0;
        int pixelCount = 0;
        int step = 10; // performance optimization (skip pixels)
        for (int x = 0; x < width; x += step) {
            for (int y = 0; y < height; y += step) {
                int pixel = bitmap.getPixel(x, y);
                int r = Color.red(pixel);
                int g = Color.green(pixel);
                int b = Color.blue(pixel);
                float[] hsv = new float[3];
                Color.RGBToHSV(r, g, b, hsv);
                float saturation = hsv[1]; // 0 to 1
                float brightness = hsv[2]; // 0 to 1
                totalSaturation += saturation;
                totalBrightness += brightness;
                pixelCount++;
            }
        }
        float avgSaturation = totalSaturation / pixelCount;
        float avgBrightness = totalBrightness / pixelCount;
        // Combine both
        float score = (avgSaturation * 0.6f + avgBrightness * 0.4f) * 10;
        return Math.min(score, 10f);
    }

    private void animateViews() {
        Animation slideUp = AnimationUtils.loadAnimation(getContext(), R.anim.slide_up);
        sensorDataCard.startAnimation(slideUp);

        Animation pulse = AnimationUtils.loadAnimation(getContext(), R.anim.button_pulse);
        btnConnectSensors.startAnimation(pulse);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(getContext(), "Camera permission required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private LanguageModel getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        String name = prefs.getString("language_name", "English");
        String code = prefs.getString("language_code", "en");
        return new LanguageModel(name, code);
    }

    private void translationViews(View rootView) {
        LanguageManager.init(getSavedLanguage(requireContext()).code, () -> LanguageManager.translateView(rootView));
    }

    @Override
    public void onDestroyView() {
        if (sensorDataListener != null) reference.removeEventListener(sensorDataListener);
        if (countDownTimer != null) countDownTimer.cancel();
        super.onDestroyView();
    }
}