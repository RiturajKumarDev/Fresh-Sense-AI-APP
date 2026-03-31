package com.rituraj.freshsenseai.model;

public class SensorData {
    private float co2;
    private float ethanol;
    private float humidity;
    private float mq135;
    private float temp;

    public SensorData() {
    }

    public float getCo2() {
        return co2;
    }

    public void setCo2(float co2) {
        this.co2 = co2;
    }

    public float getEthanol() {
        return ethanol;
    }

    public void setEthanol(float ethanol) {
        this.ethanol = ethanol;
    }

    public float getHumidity() {
        return humidity;
    }

    public void setHumidity(float humidity) {
        this.humidity = humidity;
    }

    public float getMq135() {
        return mq135;
    }

    public void setMq135(float mq135) {
        this.mq135 = mq135;
    }

    public float getTemp() {
        return temp;
    }

    public void setTemp(float temp) {
        this.temp = temp;
    }
}