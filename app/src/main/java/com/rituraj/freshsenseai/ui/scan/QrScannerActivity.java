package com.rituraj.freshsenseai.ui.scan;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.model.LanguageModel;
import com.rituraj.freshsenseai.translationLanguage.LanguageManager;
import com.rituraj.freshsenseai.ui.scanResult.ScanResultActivity;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QrScannerActivity extends AppCompatActivity {
    private Button btnScanQr;
    private TextView tvResult;
    private GmsBarcodeScanner scanner;
    private CardView resultCard;
    private MaterialButton btnConnect;
    private String deviceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_qr_scanner);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        fun();
        translationViews();
    }

    private void fun() {
        btnScanQr = findViewById(R.id.btnScanQr);
        tvResult = findViewById(R.id.tvResult);
        resultCard = findViewById(R.id.resultCard);
        btnConnect = findViewById(R.id.btnConnect);

        GmsBarcodeScannerOptions options = new GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build();
        scanner = GmsBarcodeScanning.getClient(this, options);
        btnScanQr.setOnClickListener(v -> startScan());
        btnConnect.setOnClickListener((v) -> {
            saveDevice();
        });
    }

    private void saveDevice() {
        Toast.makeText(this, "Saved Device", Toast.LENGTH_SHORT).show();
        SharedPreferences prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("DEVICE_ID", deviceId);
        editor.apply();
        finish();
    }

    private String extractDeviceId(String qrText) {
        Pattern pattern = Pattern.compile("Device Id\\s*:\\s*(\\S+)");
        Matcher matcher = pattern.matcher(qrText);
        if (matcher.find()) {
            return matcher.group(1); // DVC1711698600
        }
        return null;
    }

    private void startScan() {
        if (scanner == null) {
            Toast.makeText(this, "Scanner not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        Task<Barcode> task = scanner.startScan();

        task.addOnSuccessListener(barcode -> {
            String value = barcode.getRawValue();

            if (value != null && !value.isEmpty()) {
                resultCard.setVisibility(View.VISIBLE);
                tvResult.setText(value);
                deviceId = extractDeviceId(value);
            } else {
                tvResult.setText("QR scanned, but value is empty");
                Toast.makeText(this, "QR scanned but empty", Toast.LENGTH_SHORT).show();
            }
        });

        task.addOnCanceledListener(() ->
                Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show()
        );

        task.addOnFailureListener(e -> {
            String message = "Scan failed: " + e.getMessage();

            if (e instanceof com.google.mlkit.common.MlKitException) {
                com.google.mlkit.common.MlKitException ex =
                        (com.google.mlkit.common.MlKitException) e;
                message += " | Code: " + ex.getErrorCode();
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        });
    }

    private LanguageModel getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        String name = prefs.getString("language_name", "English");
        String code = prefs.getString("language_code", "en");
        return new LanguageModel(name, code);
    }

    private void translationViews() {
        LanguageManager.init(getSavedLanguage(QrScannerActivity.this).code, () -> LanguageManager.translateView(getWindow().getDecorView()));
    }
}
