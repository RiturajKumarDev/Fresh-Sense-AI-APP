package com.rituraj.freshsenseai.model;

public class ScanResult {
    private String scanResultId;
    private String fruitName;
    private int freshnessScore;
    private String status;
    private String scanTime;
    private float remainingLife;
    private int iconResId;
    private boolean isNew;
    private String hash;
    private String blockchainResult;

    public ScanResult() {
    }

    public ScanResult(String fruitName, int freshnessScore, String status, String scanTime, float remainingLife) {
        this.fruitName = fruitName;
        this.freshnessScore = freshnessScore;
        this.status = status;
        this.scanTime = scanTime;
        this.remainingLife = remainingLife;
    }

    public ScanResult(String fruitName, int freshnessScore, String status,
                      String scanTime, float remainingLife, int iconResId, boolean isNew) {
        this.fruitName = fruitName;
        this.freshnessScore = freshnessScore;
        this.status = status;
        this.scanTime = scanTime;
        this.remainingLife = remainingLife;
        this.iconResId = iconResId;
        this.isNew = isNew;
    }

    public String getScanResultId() {
        return scanResultId;
    }

    public void setScanResultId(String scanResultId) {
        this.scanResultId = scanResultId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }

    public void setNew(boolean aNew) {
        isNew = aNew;
    }

    public void setFruitName(String fruitName) {
        this.fruitName = fruitName;
    }

    public void setFreshnessScore(int freshnessScore) {
        this.freshnessScore = freshnessScore;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setScanTime(String scanTime) {
        this.scanTime = scanTime;
    }

    public float getRemainingLife() {
        return remainingLife;
    }

    public void setRemainingLife(float remainingLife) {
        this.remainingLife = remainingLife;
    }

    public String getFruitName() {
        return fruitName;
    }

    public int getFreshnessScore() {
        return freshnessScore;
    }

    public String getStatus() {
        return status;
    }

    public String getScanTime() {
        return scanTime;
    }

    public int getIconResId() {
        return iconResId;
    }

    public boolean isNew() {
        return isNew;
    }

    public String getHash() {
        return hash;
    }

    public void setHash(String hash) {
        this.hash = hash;
    }

    public String getBlockchainResult() {
        return blockchainResult;
    }

    public void setBlockchainResult(String blockchainResult) {
        this.blockchainResult = blockchainResult;
    }
}