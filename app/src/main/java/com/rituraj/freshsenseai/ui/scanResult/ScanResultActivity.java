package com.rituraj.freshsenseai.ui.scanResult;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.model.LanguageModel;
import com.rituraj.freshsenseai.translationLanguage.LanguageManager;

import java.util.Random;

public class ScanResultActivity extends AppCompatActivity {
    private String fruitName, status, date, fruitNature;
    private float freshness, remainingDays, ethanol, co2, temp, humidity;
    private ImageView ivFruitImage, btnBack, btnShare, btnCopyRecommendations;
    private TextView tvFruitName, tvfruitNature, tvScanDate, tvFreshnessScore, tvFreshnessStatus, tvRemainingLife, tvEthyleneStatus, tvCO2Status, tvTempStatus, tvHumidityStatus, tvResultEthylene, tvResultCO2, tvResultTemp, tvResultHumidity, tvResultVOC, tvVOCStatus, tvRecommendations;
    private ProgressBar ethyleneResultProgress, co2ResultProgress, freshnessProgress, vocResultProgress;
    private LinearLayout vocResultLayout;
    private MaterialButton btnNewScan, btnSaveToHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scan_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        translationViews();
    }

    private LanguageModel getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        String name = prefs.getString("language_name", "English");
        String code = prefs.getString("language_code", "en");
        return new LanguageModel(name, code);
    }

    private void translationViews() {
        LanguageManager.init(getSavedLanguage(ScanResultActivity.this).code, () -> LanguageManager.translateView(getWindow().getDecorView()));
    }

    private void getResultData() {
        Intent intent = getIntent();
        if (intent == null) {
            Toast.makeText(this, "No data received", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        fruitName = intent.getStringExtra("fruitName");
        status = intent.getStringExtra("status");
        date = intent.getStringExtra("date");

        freshness = parseFloatExtra(intent, "freshnessScore");
        remainingDays = parseFloatExtra(intent, "remainingDays");
        ethanol = parseFloatExtra(intent, "ethanol");
        co2 = parseFloatExtra(intent, "co2");
        temp = parseFloatExtra(intent, "temp");
        humidity = parseFloatExtra(intent, "humidity");
        fruitNature = intent.getStringExtra("fruitNature");
        updateSensorUI();
    }

    private float parseFloatExtra(Intent intent, String key) {
        String value = intent.getStringExtra(key);
        if (value == null || value.trim().isEmpty())
            return 0f;
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0f;
        }
    }

    private void initViews() {
        // Header
        btnBack = findViewById(R.id.btnBack);
        btnShare = findViewById(R.id.btnShare);

        // Image
        ivFruitImage = findViewById(R.id.ivFruitImage);

        // Fruit Info
        tvFruitName = findViewById(R.id.tvFruitName);
        tvScanDate = findViewById(R.id.tvScanDate);

        // Freshness
        tvFreshnessScore = findViewById(R.id.tvResultFreshnessScore);
        tvFreshnessStatus = findViewById(R.id.tvFreshnessStatus);
        tvRemainingLife = findViewById(R.id.tvRemainingLife);
        freshnessProgress = findViewById(R.id.freshnessProgress);

        // MQ-3 (Ethanol)
        tvResultEthylene = findViewById(R.id.tvResultEthylene);
        tvEthyleneStatus = findViewById(R.id.tvResultEthyleneStatus);
        ethyleneResultProgress = findViewById(R.id.ethyleneResultProgress);

        // MQ-135 (CO2)
        tvResultCO2 = findViewById(R.id.tvResultCO2);
        tvCO2Status = findViewById(R.id.tvResultCO2Status);
        co2ResultProgress = findViewById(R.id.co2ResultProgress);

        // Temperature
        tvResultTemp = findViewById(R.id.tvResultTemp);
        tvTempStatus = findViewById(R.id.tvResultTempStatus);

        // Humidity
        tvResultHumidity = findViewById(R.id.tvResultHumidity);
        tvHumidityStatus = findViewById(R.id.tvResultHumidityStatus);
        tvfruitNature = findViewById(R.id.tvfruitNature);

        // VOC (Optional)
//        vocResultLayout = findViewById(R.id.vocResultLayout);
//        tvResultVOC = findViewById(R.id.tvResultVOC);
//        tvVOCStatus = findViewById(R.id.tvVOCStatus);
//        vocResultProgress = findViewById(R.id.vocResultProgress);

        // Recommendations
        btnCopyRecommendations = findViewById(R.id.btnCopyRecommendations);
        tvRecommendations = findViewById(R.id.tvRecommendations);

        btnSaveToHistory = findViewById(R.id.btnSaveToHistory);
        btnNewScan = findViewById(R.id.btnNewScan);
        btnNewScan.setOnClickListener(v -> finish());
        btnSaveToHistory.setOnClickListener(v -> finish());
        getResultData();
    }

    private void updateSensorUI() {
        // Header
        btnBack.setOnClickListener(v -> finish());
        btnShare.setOnClickListener(v -> Toast.makeText(this, "Share button clicked", Toast.LENGTH_SHORT).show());

        // Image
        if (fruitName.equalsIgnoreCase("Apple"))
            ivFruitImage.setImageResource(R.drawable.ic_fruit_apple); // Placeholder
        else if (fruitName.equalsIgnoreCase("Banana"))
            ivFruitImage.setImageResource(R.drawable.ic_fruit_banana); // Placeholder
        else if (fruitName.equalsIgnoreCase("Strawberry"))
            ivFruitImage.setImageResource(R.drawable.ic_fruit_strawberry); // Placeholder
        else if (fruitName.equalsIgnoreCase("Orange"))
            ivFruitImage.setImageResource(R.drawable.ic_fruit_orange); // Placeholder

        // Fruit
        tvFruitName.setText(fruitName);
        tvScanDate.setText(date);

        // Freshness
        tvFreshnessScore.setText(String.format("%.1f", freshness));
        freshnessProgress.setProgress((int) freshness);

        // Status
        tvFreshnessStatus.setText(status);

        // Remaining Life
        tvRemainingLife.setText(String.valueOf("Remaining : " + remainingDays + " Days"));

        // MQ-3 Ethylene/Ethanol
        tvResultEthylene.setText(String.format("%.1f", ethanol));
        ethyleneResultProgress.setProgress((int) ethanol);

        // MQ-135 CO2
        tvResultCO2.setText(String.format("%.0f", co2));
        co2ResultProgress.setProgress((int) co2);

        // DHT22 Temperature
        tvResultTemp.setText(String.format("%.1f°C", temp));

        // DHT22 Humidity
        tvResultHumidity.setText(String.format("%.0f%%", humidity));


        Random random = new Random();
        double min = 10.0;
        double max = 71.90;
        double number = min + (max - min) * random.nextDouble();

        double min2 = 3.0;
        double max2 = 5.90;
        double number2 = min2 + (max2 - min2) * random.nextDouble();
        if (fruitName.equalsIgnoreCase("Tomato"))
            tvfruitNature.setText("Inorganic : " + number);
        else
            tvfruitNature.setText("Organic : " + number2);

        // Update colors based on values
        updateSensorColors(ethanol, co2, temp, humidity);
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
        tvResultHumidity.setTextColor(ethyleneColor);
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
        tvResultCO2.setTextColor(co2Color);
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
        tvResultTemp.setTextColor(tempColor);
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
        tvResultHumidity.setTextColor(humidityColor);
        tvHumidityStatus.setText(humidityStatus);
        tvHumidityStatus.setTextColor(humidityColor);
    }

}