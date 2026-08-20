package com.rituraj.freshsenseai.ui.history;

import androidx.lifecycle.ViewModelProvider;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.adapter.RecentScanAdapter;
import com.rituraj.freshsenseai.model.LanguageModel;
import com.rituraj.freshsenseai.model.ScanResult;
import com.rituraj.freshsenseai.translationLanguage.LanguageManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryFragment extends Fragment {
    private View view;
    private HistoryViewModel mViewModel;
    private FirebaseDatabase database;
    private DatabaseReference reference;
    private FirebaseAuth auth;
    private String userId;
    private RecyclerView scanFruitHistoryRecycleView;
    private RecentScanAdapter recentScanAdapter;
    private List<ScanResult> recentScansList = new ArrayList<>();
    private LinearLayout emptyStateLayout;

    public static HistoryFragment newInstance() {
        return new HistoryFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_history, container, false);
        fun();
        translationViews(view);
        return view;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(HistoryViewModel.class);
        // TODO: Use the ViewModel
    }

    private void fun() {
        initViews();
        setupRecyclerView();
        getHistoryData();
    }

    private void initViews() {
        database = FirebaseDatabase.getInstance();
        reference = database.getReference();
        auth = FirebaseAuth.getInstance();
        userId = auth.getCurrentUser().getUid();
        scanFruitHistoryRecycleView = view.findViewById(R.id.scanFruitHistoryRecycleView);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);
    }

    private void getHistoryData() {
        reference = database.getReference().child("ScanResults").child(userId);
        reference.keepSynced(true);
        reference.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                if (snapshot.exists()) {
                    ScanResult scanResult = snapshot.getValue(ScanResult.class);
                    if (scanResult != null) {
                        emptyStateLayout.setVisibility(View.GONE);
                        scanResult.setScanResultId(snapshot.getKey());
                        recentScansList.add(0, scanResult);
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

            }
        });
    }

    private void setupRecyclerView() {
        if (scanFruitHistoryRecycleView != null) {
            recentScanAdapter = new RecentScanAdapter(recentScansList, new RecentScanAdapter.OnScanItemClickListener() {
                @Override
                public void onItemClick(ScanResult scanResult, int position) {
                    showScanDetails(scanResult, position);
                }
            });
            scanFruitHistoryRecycleView.setLayoutManager(new LinearLayoutManager(getContext()));
            scanFruitHistoryRecycleView.setAdapter(recentScanAdapter);
        }
    }

    private void showScanDetails(ScanResult scan, int position) {
        String info = scan.getFruitName() + " - Freshness: " + scan.getFreshnessScore() + "%";
        showDeleteHistoryDialog(info, position);
    }

    private void showDeleteHistoryDialog(String info, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Delete Scan History");
        builder.setMessage(info + "\n\n" +
                "Do you want to delete this scan history?\n\n" +
                "This action cannot be undone."
        );

        builder.setPositiveButton("Delete", (dialog, which) -> {
            ScanResult scanResult = recentScansList.get(position);
            if (scanResult != null && scanResult.getScanResultId() != null) {
                reference.child(scanResult.getScanResultId()).removeValue()
                        .addOnSuccessListener(unused ->
                                Toast.makeText(requireContext(), "History deleted", Toast.LENGTH_SHORT).show()
                        )
                        .addOnFailureListener(e ->
                                Toast.makeText(requireContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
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
}