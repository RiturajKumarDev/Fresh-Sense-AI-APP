package com.rituraj.freshsenseai.ui.profile;

import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.rituraj.freshsenseai.model.ScanResult;
import com.rituraj.freshsenseai.model.User;
import com.rituraj.freshsenseai.ui.auth.LoginActivity;

import java.util.ArrayList;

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

    public static ProfileFragment newInstance() {
        return new ProfileFragment();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_profile, container, false);
        fun();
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

    @Override
    public void onDestroyView() {
        reference.removeEventListener(sensorDataListener);
        super.onDestroyView();
    }
}