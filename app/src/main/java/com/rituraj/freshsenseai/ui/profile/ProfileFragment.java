package com.rituraj.freshsenseai.ui.profile;

import androidx.lifecycle.ViewModelProvider;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.model.LanguageModel;
import com.rituraj.freshsenseai.model.ScanResult;
import com.rituraj.freshsenseai.model.User;
import com.rituraj.freshsenseai.translationLanguage.LanguageManager;
import com.rituraj.freshsenseai.ui.auth.LoginActivity;

import java.util.ArrayList;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFragment extends Fragment {
    private View view;
    private ProfileViewModel mViewModel;

    private FirebaseDatabase database;
    private FirebaseAuth auth;
    private DatabaseReference reference;
    private ValueEventListener sensorDataListener;
    private User user = new User();
    private CircleImageView profileImage;
    private TextView tvUserName, tvUserEmail;
    private TextView tvProfileTotalScans, tvProfileAvgFreshness;
    private MaterialButton btnLogout;
    private String userId;
    private ArrayList<ScanResult> scanResults = new ArrayList<>();
    private float totalFreshness = 0.0f;
    private LinearLayout llHelpCenter, llFeedback, llRateApp, llAbout, llTheme, llLanguage;
    private Switch switchNotifications;

    public static ProfileFragment newInstance() {
        return new ProfileFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_profile, container, false);
        fun();
        translationViews(view);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        // TODO: Use the ViewModel
    }

    private void fun() {
        initDatabase();
        initViews();
        setUserData();
        getScansData();
    }

    private void initDatabase() {
        database = FirebaseDatabase.getInstance();
        reference = database.getReference();
        auth = FirebaseAuth.getInstance();
        FirebaseUser user1 = auth.getCurrentUser();
        if (user1 == null) {
            return;
        }
        userId = user1.getUid();
        user.setUserId(auth.getCurrentUser().getUid());
        user.setEmail(auth.getCurrentUser().getEmail());
        user.setUserName(auth.getCurrentUser().getDisplayName());
        user.setProfileUrl(String.valueOf(auth.getCurrentUser().getPhotoUrl()));
    }

    private void initViews() {
        profileImage = view.findViewById(R.id.profileImage);
        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        btnLogout = view.findViewById(R.id.btnLogout);
        tvProfileTotalScans = view.findViewById(R.id.tvProfileTotalScans);
        tvProfileAvgFreshness = view.findViewById(R.id.tvProfileAvgFreshness);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        llTheme = view.findViewById(R.id.llTheme);
        llLanguage = view.findViewById(R.id.llLanguage);
        llHelpCenter = view.findViewById(R.id.llHelpCenter);
        llFeedback = view.findViewById(R.id.llFeedback);
        llRateApp = view.findViewById(R.id.llRateApp);
        llAbout = view.findViewById(R.id.llAbout);

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(requireContext(), "Notifications ON", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Notifications OFF", Toast.LENGTH_SHORT).show();
            }
        });
        llTheme.setOnClickListener(v -> showThemeDialog());
        llLanguage.setOnClickListener(v -> showLanguageDialog());
        llHelpCenter.setOnClickListener(v -> showSupportDialog());
        llAbout.setOnClickListener(v -> showAboutDialog());
        llFeedback.setOnClickListener((v) -> {
            String url = "https://play.google.com/store/apps/details?id=com.rituraj.freshsenseai";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });
        llRateApp.setOnClickListener((v) -> {
            String url = "https://play.google.com/store/apps/details?id=com.rituraj.freshsenseai";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });
        btnLogout.setOnClickListener((v) -> {
            auth = FirebaseAuth.getInstance();
            auth.signOut();
            startActivity(new Intent(requireActivity(), LoginActivity.class));
            requireActivity().finish();
            Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show();
        });
    }

    private void setUserData() {
        reference = database.getReference().child("Users").child(user.getUserId());
        reference.keepSynced(true);
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user1 = snapshot.getValue(User.class);
                    if (user1 != null) {
                        tvUserName.setText(user1.getUserName());
                        tvUserEmail.setText(user.getEmail());

                        Glide.with(requireContext()).load(user1.getProfileUrl()).placeholder(R.drawable.outline_account_circle_24).error(R.drawable.outline_account_circle_24).into(profileImage);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void getScansData() {
        reference = database.getReference().child("ScanResults").child(userId);
        reference.keepSynced(true);
        sensorDataListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        ScanResult scanResult = dataSnapshot.getValue(ScanResult.class);
                        if (scanResult != null) {
                            scanResults.add(scanResult);
                            totalFreshness += scanResult.getFreshnessScore();
                        }
                    }
                    float avgFreshness = totalFreshness / snapshot.getChildrenCount();
                    setScansData(avgFreshness);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        reference.addValueEventListener(sensorDataListener);
    }

    private void setScansData(float avgFreshness) {
        tvProfileTotalScans.setText(String.valueOf(scanResults.size()));
        tvProfileAvgFreshness.setText(String.valueOf(avgFreshness));
    }

    private void showSupportDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_support, null);
        builder.setView(dialogView);

        TextView tvCall = dialogView.findViewById(R.id.tvCall);
        TextView tvChat = dialogView.findViewById(R.id.tvChat);
        TextView tvEmail = dialogView.findViewById(R.id.tvEmail);

        AlertDialog dialog = builder.create();

        tvCall.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Calling ...", Toast.LENGTH_SHORT).show();
            String phoneNumber = "tel:9876543210";
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse(phoneNumber));
            startActivity(intent);
            dialog.dismiss();
        });

        tvChat.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Opening live chat...", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        tvEmail.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Opening email...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:reshsense.ai@gmail.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Support Request");
            intent.putExtra(Intent.EXTRA_TEXT, "Hello Support Team,");
            startActivity(Intent.createChooser(intent, "Send Email"));
            dialog.dismiss();
        });
        dialog.show();
    }

    private void showThemeDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("App Theme")
                .setMessage("Currently, only light theme is supported.")
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showLanguageDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        String[] languages = {"English", "हिन्दी"};
        builder.setTitle("Select Language");
        builder.setItems(languages, (dialog, which) -> {
            switch (which) {
                case 0:
                    setLocale("en");
                    break;
                case 1:
                    setLocale("hi");
                    break;
            }
        });
        builder.show();
    }

    private void setLocale(String langCode) {
        saveLanguage(langCode);
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        requireContext().getResources().updateConfiguration(
                config,
                requireContext().getResources().getDisplayMetrics()
        );
        requireActivity().recreate();
    }

    private void saveLanguage(String lang) {
        SharedPreferences prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        prefs.edit().putString("language_code", lang).apply();
    }

    private void showAboutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("About Fresh Sense AI");
        builder.setMessage(
                "Fresh Sense AI is a smart fruit freshness detection app designed to help users monitor the condition of fruits using sensor data and AI-based analysis.\n\n" +
                        "This app can analyze parameters like ethanol, CO2, temperature, and humidity to estimate freshness status and support better storage and usage decisions.\n\n" +
                        "Main Features:\n" +
                        "• Scan and connect devices\n" +
                        "• View sensor readings in real time\n" +
                        "• Check fruit freshness status\n" +
                        "• Track previous scan history\n" +
                        "• Simple and user-friendly interface\n\n" +
                        "Fresh Sense AI aims to reduce food waste and make freshness monitoring smarter and easier.\n" +
                        "Version 1.0.0"
        );

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.show();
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
        reference.removeEventListener(sensorDataListener);
        super.onDestroyView();
    }
}