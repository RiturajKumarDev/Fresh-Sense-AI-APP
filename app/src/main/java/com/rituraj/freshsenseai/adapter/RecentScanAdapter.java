package com.rituraj.freshsenseai.adapter;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;


import com.rituraj.freshsenseai.R;
import com.rituraj.freshsenseai.model.ScanResult;

import java.util.List;

public class RecentScanAdapter extends RecyclerView.Adapter<RecentScanAdapter.ViewHolder> {
    private List<ScanResult> scanResults;
    private OnScanItemClickListener listener;

    public interface OnScanItemClickListener {
        void onItemClick(ScanResult scanResult, int position);
    }

    public RecentScanAdapter(List<ScanResult> scanResults, OnScanItemClickListener listener) {
        this.scanResults = scanResults;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_scan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScanResult scan = scanResults.get(position);

        // Set circular progress
        int total = scan.getFreshnessScore();
        Handler handler = new Handler();
        for (int i = 0; i <= total; i++) {
            int finalI = i;
            handler.postDelayed(() -> {
                holder.freshnessScore.setText(String.valueOf(finalI + "%"));
                holder.scoreProgress.setProgress(finalI);
            }, i * 50L);
            if (finalI == total) {
                handler.postDelayed(() -> {
                    holder.freshnessScore.setText(String.valueOf(total + "%"));
                    holder.scoreProgress.setProgress(total);
                }, i * 50L);
            }
        }

        holder.fruitIcon.setImageResource(scan.getIconResId());
        if (scan.getFruitName().equalsIgnoreCase("Apple"))
            holder.fruitIcon.setImageResource(R.drawable.ic_fruit_apple); // Placeholder
        else if (scan.getFruitName().equalsIgnoreCase("Banana"))
            holder.fruitIcon.setImageResource(R.drawable.ic_fruit_banana); // Placeholder
        else if (scan.getFruitName().equalsIgnoreCase("Strawberry"))
            holder.fruitIcon.setImageResource(R.drawable.ic_fruit_strawberry); // Placeholder
        else if (scan.getFruitName().equalsIgnoreCase("Orange"))
            holder.fruitIcon.setImageResource(R.drawable.ic_fruit_orange); // Placeholder

        holder.fruitName.setText(scan.getFruitName());
        holder.freshnessStatus.setText(scan.getStatus());
        holder.scanTime.setText(scan.getScanTime());
        holder.freshnessRemainingLife.setText(String.valueOf(scan.getRemainingLife() + " Days"));

        // Set color based on freshness
        int color;
        int badgeColor;
        if (scan.getFreshnessScore() >= 80) {
            color = holder.itemView.getContext().getResources().getColor(R.color.fresh_green);
            badgeColor = R.drawable.badge_green;
            holder.freshnessStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.fresh_green));
            holder.freshnessRemainingLife.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.fresh_green));
        } else if (scan.getFreshnessScore() >= 60) {
            color = holder.itemView.getContext().getResources().getColor(R.color.ripe_orange);
            badgeColor = R.drawable.badge_orange;
            holder.freshnessStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.ripe_orange));
            holder.freshnessRemainingLife.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.ripe_orange));
        } else {
            color = holder.itemView.getContext().getResources().getColor(R.color.overripe_red);
            badgeColor = R.drawable.badge_red;
            holder.freshnessStatus.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.overripe_red));
            holder.freshnessRemainingLife.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.overripe_red));
        }

        holder.freshnessScore.setTextColor(color);

        // Update status badge background
        holder.freshnessStatus.setBackgroundResource(scan.getFreshnessScore() >= 80 ? R.drawable.status_badge_green :
                (scan.getFreshnessScore() >= 60 ? R.drawable.status_badge_orange :
                        R.drawable.status_badge_red));

        // Show badge if needed
        if (scan.isNew()) {
            holder.freshnessBadge.setVisibility(View.VISIBLE);
        } else {
            holder.freshnessBadge.setVisibility(View.GONE);
        }

        holder.cardView.setOnClickListener((v) -> {
            listener.onItemClick(scan, position);
        });
    }

    @Override
    public int getItemCount() {
        return scanResults.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView fruitIcon;
        TextView fruitName;
        TextView freshnessStatus;
        TextView freshnessScore;
        TextView scanTime;
        TextView freshnessRemainingLife;
        TextView sdfsd;
        ProgressBar scoreProgress;
        View freshnessBadge;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            fruitIcon = itemView.findViewById(R.id.fruitIcon);
            fruitName = itemView.findViewById(R.id.fruitName);
            freshnessStatus = itemView.findViewById(R.id.freshnessStatus);
            freshnessScore = itemView.findViewById(R.id.freshnessScore);
            scanTime = itemView.findViewById(R.id.scanTime);
            freshnessRemainingLife = itemView.findViewById(R.id.freshnessRemainingLife);
            sdfsd = itemView.findViewById(R.id.sdfsd);
            scoreProgress = itemView.findViewById(R.id.scoreProgress);
            freshnessBadge = itemView.findViewById(R.id.freshnessBadge);
        }
    }
}