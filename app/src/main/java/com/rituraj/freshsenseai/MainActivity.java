package com.rituraj.freshsenseai;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.rituraj.freshsenseai.databinding.ActivityMainBinding;
import com.rituraj.freshsenseai.model.ScanResult;
import com.rituraj.freshsenseai.ui.history.ShowNotificationActivity;
import com.rituraj.freshsenseai.ui.scan.GenerateQrCodeActivity;
import com.rituraj.freshsenseai.ui.scan.QrScannerActivity;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private DatabaseReference reference;
    private FirebaseUser user;
    public String userId;
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.splash_gradient_center));
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        Toolbar toolbar = findViewById(R.id.main_top_toolbar);
        setSupportActionBar(toolbar);
        BottomNavigationView navView = findViewById(R.id.nav_view);
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(R.id.navigation_home, R.id.navigation_scan, R.id.navigation_history,
                R.id.navigation_profile).build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupWithNavController(binding.navView, navController);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        TopToolBarSetting();
        init();
    }

    private void TopToolBarSetting() {
        Toolbar mainToolBar = findViewById(R.id.main_top_toolbar);
        setSupportActionBar(mainToolBar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.baseline_energy_savings_leaf_24);
            getSupportActionBar().setSubtitle("The Future of Freshness");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, you can send notifications
            } else {
                // Permission denied, show a message or handle accordingly
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.top_nav_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.top_notifications) {
            BottomNavigationView navView = findViewById(R.id.nav_view);
            navView.setSelectedItemId(R.id.navigation_history);
            return true;
        } else if (itemId == android.R.id.home) {
            if (user.getEmail().equalsIgnoreCase("riturajkumar1105@gmail.com"))
                startActivity(new Intent(MainActivity.this, GenerateQrCodeActivity.class));
            else {
                BottomNavigationView navView = findViewById(R.id.nav_view);
                navView.setSelectedItemId(R.id.navigation_home);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void init() {
        database = FirebaseDatabase.getInstance();
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        userId = user.getUid();
        fun();
    }

    private void fun() {
        binding.chatBotOpenButton.setOnClickListener((v) -> {
            Toast.makeText(this, "Opening chat ....", Toast.LENGTH_SHORT).show();
        });
        binding.openQrScanBtn.setOnClickListener((v) -> {
            startActivity(new Intent(MainActivity.this, QrScannerActivity.class));
        });
        manageNotification();
    }

    public void manageNotification() {
        DatabaseReference reference = database.getReference().child("ScanResults").child(userId);
        reference.keepSynced(true);
        reference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                ScanResult scanResult = snapshot.getValue(ScanResult.class);
                if (scanResult != null) {
                    scanResult.setScanResultId(snapshot.getKey());
                    long currTimestamp = System.currentTimeMillis();
                    long projectTimestamp = Long.parseLong(scanResult.getScanResultId());
                    long days = (long) scanResult.getRemainingLife();
                    long remainingLifeMs = days * 24L * 60 * 60 * 1000;
                    long elapsedTime = currTimestamp - projectTimestamp;
                    long notifyTime = remainingLifeMs - elapsedTime;
                    long twoDays = 2L * 24 * 60 * 60 * 1000;
                    if (notifyTime <= twoDays) {
                        notificationSetting(scanResult);
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    public void notificationSetting(ScanResult scanResult) {
        final String CHANNEL_ID = "New Event Fruit";
        final String CHANNEL_NAME = "New Event Notifications";
        final int REQUEST_CODE = 100;
        Drawable drawable = ResourcesCompat.getDrawable(getResources(), R.drawable.fresh_sense_ai_img, null);
        Bitmap largeIcon = ((BitmapDrawable) drawable).getBitmap();

        Intent intent = new Intent(MainActivity.this, ShowNotificationActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("ScanResultId", scanResult.getScanResultId());
        PendingIntent pendingIntent = PendingIntent.getActivity(this, REQUEST_CODE, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String text = "";
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        Notification newProjectNotification;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            newProjectNotification = new Notification.Builder(this).setSmallIcon(R.drawable.fresh_sense_ai_img) // app icon
                    .setLargeIcon(largeIcon) // notification icon
                    .setContentTitle("Consume the fruit!!")
                    .setContentText(scanResult.getFruitName())
                    .setChannelId(CHANNEL_ID)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setDefaults(Notification.DEFAULT_ALL)
                    .build();
            manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH));
        } else {
            newProjectNotification = new Notification.Builder(this)
                    .setSmallIcon(R.drawable.fresh_sense_ai_img) // app icon
                    .setLargeIcon(largeIcon)
                    .setContentTitle("Consume the fruit!!")
                    .setContentText(scanResult.getFruitName())
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true).setDefaults(Notification.DEFAULT_ALL)
                    .build();
        }
        manager.notify((int) System.currentTimeMillis(), newProjectNotification);
    }

}
