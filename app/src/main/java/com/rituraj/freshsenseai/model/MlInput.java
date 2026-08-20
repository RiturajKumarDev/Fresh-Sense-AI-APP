package com.rituraj.freshsenseai.model;

public class MlInput {
    private float ethanol, co2, temp, humidity;
    private String storageType, fruitName;
    private int daysPassed;
    private float colorScore, weight;
    private float sulphides;

    public MlInput() {
    }

    public MlInput(float ethanol, float co2, float temp, float humidity, String storageType, String fruitName, int daysPassed, float colorScore, float weight) {
        this.ethanol = ethanol;
        this.co2 = co2;
        this.temp = temp;
        this.humidity = humidity;
        this.storageType = storageType;
        this.fruitName = fruitName;
        this.daysPassed = daysPassed;
        this.colorScore = colorScore;
        this.weight = weight;
    }

    public MlInput(float ethanol, float sulphides, float co2, float temp, float humidity, String storageType, String fruitName, int daysPassed, float colorScore, float weight) {
        this.ethanol = ethanol;
        this.sulphides = sulphides;
        this.co2 = co2;
        this.temp = temp;
        this.humidity = humidity;
        this.storageType = storageType;
    }

    public float getEthanol() {
        return ethanol;
    }

    public void setEthanol(float ethanol) {
        this.ethanol = ethanol;
    }

    public float getCo2() {
        return co2;
    }

    public void setCo2(float co2) {
        this.co2 = co2;
    }

    public float getTemp() {
        return temp;
    }

    public void setTemp(float temp) {
        this.temp = temp;
    }

    public float getHumidity() {
        return humidity;
    }

    public void setHumidity(float humidity) {
        this.humidity = humidity;
    }

    public String getStorageType() {
        return storageType;
    }

    public void setStorageType(String storageType) {
        this.storageType = storageType;
    }

    public String getFruitName() {
        return fruitName;
    }

    public void setFruitName(String fruitName) {
        this.fruitName = fruitName;
    }

    public int getDaysPassed() {
        return daysPassed;
    }

    public void setDaysPassed(int daysPassed) {
        this.daysPassed = daysPassed;
    }

    public float getColorScore() {
        return colorScore;
    }

    public void setColorScore(float colorScore) {
        this.colorScore = colorScore;
    }

    public float getWeight() {
        return weight;
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }

    public float getSulphides() {
        return sulphides;
    }

    public void setSulphides(float sulphides) {
        this.sulphides = sulphides;
    }
}
