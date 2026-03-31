package com.rituraj.freshsenseai.ui.scan;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.rituraj.freshsenseai.R;

public class GenerateQrCodeActivity extends AppCompatActivity {
    private ImageView imgQR;
    private EditText editTextDeviceId, editTextDeviceName;
    private MaterialButton btnGenerateQR;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_generate_qr_code);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        initViews();
    }

    private void initViews() {
        editTextDeviceId = findViewById(R.id.editTextDeviceId);
        editTextDeviceName = findViewById(R.id.editTextDeviceName);
        btnGenerateQR = findViewById(R.id.btnGenerateQR);
        imgQR = findViewById(R.id.imgQR);

        btnGenerateQR.setOnClickListener((v) -> {
            String deviceId = editTextDeviceId.getText().toString();
            String deviceName = editTextDeviceName.getText().toString();
            if (deviceId.isEmpty()) {
                Toast.makeText(GenerateQrCodeActivity.this, "Please enter device id", Toast.LENGTH_SHORT).show();
                return;
            }
            if (deviceName.isEmpty()) {
                Toast.makeText(GenerateQrCodeActivity.this, "Please enter device name", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(GenerateQrCodeActivity.this, "Generating QR Code", Toast.LENGTH_SHORT).show();
            generateQR(deviceName, deviceId);
        });
    }

    private void generateQR(String deviceName, String deviceId) {
        try {
            String qrData =
                            "Device Name  : " + deviceName + "\n" +
                            "Device Id    : " + deviceId + "\n" +
                            "Sensor Type  : Three Sensor\n" +
                            "Status       : Ok";
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix bitMatrix = writer.encode(qrData, BarcodeFormat.QR_CODE, 600, 600);

            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);

            imgQR.setImageBitmap(bitmap);

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}