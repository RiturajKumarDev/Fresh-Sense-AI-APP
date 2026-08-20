package com.rituraj.freshsenseai.ui.home;

import androidx.lifecycle.ViewModelProvider;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.adapter.RecentScanAdapter;
import com.rituraj.freshsenseai.model.LanguageModel;
import com.rituraj.freshsenseai.model.ScanResult;
import com.rituraj.freshsenseai.model.User;
import com.rituraj.freshsenseai.translationLanguage.LanguageManager;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class HomeFragment extends Fragment {
    private FirebaseDatabase database;
    private FirebaseAuth auth;
    private DatabaseReference reference;
    private User user = new User();
    private String userId;

    // Views
    private TextView tvUserName, tvFreshnessScore, tvTotalScans, tvViewAll, tvTipContent, tvNextTip;
    private ProgressBar progressFreshness;
    private CardView cardQuickScan, cardHistory;
    private CircleImageView profileImage;
    private RecyclerView recyclerViewRecentScans;

    // Data
    private ArrayList<ScanResult> recentScansList = new ArrayList<>();
    private RecentScanAdapter recentScanAdapter;
    private String[] tips = {"Store bananas away from other fruits to prevent premature ripening", "Apples produce ethylene gas - keep them separate from other fruits", "Refrigerate berries to extend their freshness by 3-5 days", "Check for firmness - soft spots indicate overripeness in most fruits", "Citrus fruits stay fresh longer when stored in a cool, dark place", "Don't wash fruits until ready to eat - moisture promotes mold growth", "Store fruits in perforated bags to maintain proper humidity", "Ethylene gas detectors can help monitor fruit ripeness"};
    private int currentTipIndex = 0;
    private Handler tipHandler;
    private Runnable tipRunnable;
    private HomeViewModel mViewModel;

    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        initViews(view);
        setupClickListeners();
        startTipRotation();
        setupRecyclerView();
        getRecentHistory();
        translationViews(view);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        // TODO: Use the ViewModel
    }

    private void initViews(View view) {
        database = FirebaseDatabase.getInstance();
        reference = database.getReference();
        auth = FirebaseAuth.getInstance();
        FirebaseUser user1 = auth.getCurrentUser();
        userId = auth.getCurrentUser().getUid();

        tvUserName = view.findViewById(R.id.tvUserName);
        tvFreshnessScore = view.findViewById(R.id.tvFreshnessScore);
        tvTotalScans = view.findViewById(R.id.tvTotalScans);
        tvViewAll = view.findViewById(R.id.tvViewAll);
        tvTipContent = view.findViewById(R.id.tvTipContent);
        tvNextTip = view.findViewById(R.id.tvNextTip);
        progressFreshness = view.findViewById(R.id.progressFreshness);
        cardQuickScan = view.findViewById(R.id.cardQuickScan);
        cardHistory = view.findViewById(R.id.cardHistory);
        profileImage = view.findViewById(R.id.profileImage);
        recyclerViewRecentScans = view.findViewById(R.id.recyclerViewRecentScans);

        if (user1 != null) {
            user.setUserId(auth.getCurrentUser().getUid());
            user.setEmail(auth.getCurrentUser().getEmail());
            user.setUserName(auth.getCurrentUser().getDisplayName());
            user.setProfileUrl(String.valueOf(auth.getCurrentUser().getPhotoUrl()));
            setUserData();
        }
    }

    private void setupClickListeners() {
        Animation slideUp = AnimationUtils.loadAnimation(getContext(), R.anim.slide_up);
        cardQuickScan.startAnimation(slideUp);
        cardHistory.startAnimation(slideUp);

        cardQuickScan.setOnClickListener((v) -> {
            v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.button_click));
            BottomNavigationView navView = requireActivity().findViewById(R.id.nav_view);
            navView.setSelectedItemId(R.id.navigation_scan);
        });

        cardHistory.setOnClickListener((v) -> {
            v.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.button_click));
            BottomNavigationView navView = requireActivity().findViewById(R.id.nav_view);
            navView.setSelectedItemId(R.id.navigation_history);
        });

        tvViewAll.setOnClickListener((v) -> {
            BottomNavigationView navView = requireActivity().findViewById(R.id.nav_view);
            navView.setSelectedItemId(R.id.navigation_history);
        });

        tvNextTip.setOnClickListener((v) -> {
            showNextTip();
        });

        profileImage.setOnClickListener((v) -> {
            BottomNavigationView navView = requireActivity().findViewById(R.id.nav_view);
            navView.setSelectedItemId(R.id.navigation_profile);
        });
    }

    private void startTipRotation() {
        // Set initial tip
        tvTipContent.setText(tips[currentTipIndex]);

        tipHandler = new Handler();
        tipRunnable = new Runnable() {
            @Override
            public void run() {
                showNextTip();
                tipHandler.postDelayed(this, 10000); // Change tip every 10 seconds
            }
        };
        tipHandler.postDelayed(tipRunnable, 10000);
    }

    private void showNextTip() {
        currentTipIndex = (currentTipIndex + 1) % tips.length;

        // Add fade animation
        Animation fadeOut = AnimationUtils.loadAnimation(getContext(), android.R.anim.fade_out);
        Animation fadeIn = AnimationUtils.loadAnimation(getContext(), android.R.anim.fade_in);

        fadeOut.setDuration(300);
        fadeIn.setDuration(300);

        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                tvTipContent.setText(tips[currentTipIndex]);
                tvTipContent.startAnimation(fadeIn);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }
        });

        tvTipContent.startAnimation(fadeOut);
    }

    private void setupRecyclerView() {
        if (recyclerViewRecentScans != null) {
            recentScanAdapter = new RecentScanAdapter(recentScansList, new RecentScanAdapter.OnScanItemClickListener() {
                @Override
                public void onItemClick(ScanResult scanResult, int position) {
                    showScanDetails(scanResult, position);
                }
            });
            recyclerViewRecentScans.setLayoutManager(new LinearLayoutManager(getContext()));
            recyclerViewRecentScans.setAdapter(recentScanAdapter);
        }
    }

    private void setUserData() {
        reference = database.getReference().child("Users").child(userId);
        reference.keepSynced(true);
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    User user1 = snapshot.getValue(User.class);
                    if (user1 != null) {
                        tvUserName.setText(user1.getUserName());
                        Glide.with(requireContext()).load(user1.getProfileUrl()).placeholder(R.drawable.outline_account_circle_24).error(R.drawable.outline_account_circle_24).into(profileImage);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void getRecentHistory() {
        recentScansList.clear();
        reference = database.getReference().child("ScanResults").child(userId);
        reference.keepSynced(true);
        Query query = reference.limitToLast(5);
        query.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                if (snapshot.exists()) {
                    ScanResult scanResult = snapshot.getValue(ScanResult.class);
                    if (scanResult != null) {
                        scanResult.setScanResultId(snapshot.getKey());
                        recentScansList.add(0, scanResult);
                        refreshData();
                        recentScanAdapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
                String deletedId = snapshot.getKey();
                for (int i = 0; i < recentScansList.size(); i++) {
                    if (recentScansList.get(i).getScanResultId().equals(deletedId)) {
                        recentScansList.remove(i);
                        recentScanAdapter.notifyItemRemoved(i);
                        break;
                    }
                }
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(requireContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showScanDetails(ScanResult scan, int position) {
        String info = scan.getFruitName() + " - Freshness: " + scan.getFreshnessScore() + "%";
        showDeleteHistoryDialog(info, position);
    }

    private void showDeleteHistoryDialog(String info, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Delete Scan History");
        builder.setMessage(info + "\n\n" + "Do you want to delete this scan history?\n\n" + "This action cannot be undone.");

        builder.setPositiveButton("Delete", (dialog, which) -> {
            ScanResult scanResult = recentScansList.get(position);
            if (scanResult != null && scanResult.getScanResultId() != null) {
                reference.child(scanResult.getScanResultId()).removeValue().addOnSuccessListener(unused -> Toast.makeText(requireContext(), "History deleted", Toast.LENGTH_SHORT).show()).addOnFailureListener(e -> Toast.makeText(requireContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            } else {
                Toast.makeText(requireContext(), "Invalid history item", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Not Now", (dialog, which) -> dialog.dismiss());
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

    private void refreshData() {
        int total = 0;
        float sum = 0;
        for (ScanResult scanResult : recentScansList) {
            total++;
            sum += scanResult.getFreshnessScore();
        }
        int avg = (int) sum / total;

        Handler handler = new Handler();
        for (int i = 0; i <= avg; i++) {
            int finalI = i;
            handler.postDelayed(() -> {
                tvTotalScans.setText(String.valueOf(recentScansList.size()));
                tvFreshnessScore.setText(String.valueOf(finalI));
                progressFreshness.setProgress(finalI);
            }, i * 50L);
            if (finalI == avg) {
                handler.postDelayed(() -> {
                    tvTotalScans.setText(String.valueOf(recentScansList.size()));
                    tvFreshnessScore.setText(String.valueOf(avg));
                    progressFreshness.setProgress(avg);
                }, i * 50L);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (tipHandler != null && tipRunnable != null) {
            tipHandler.removeCallbacks(tipRunnable);
        }
    }
}
