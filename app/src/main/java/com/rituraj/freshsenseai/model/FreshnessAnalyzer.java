package com.rituraj.freshsenseai.model;

import java.util.HashMap;
import java.util.Map;

public class FreshnessAnalyzer {
    private String freshnessAnalyzerId;
    private String fruitName;
    private String label;
    private String timestamp;
    private String remainingLife;
    private float freshnessScore;

    public FreshnessAnalyzer() {
    }

    public String getFreshnessAnalyzerId() {
        return freshnessAnalyzerId;
    }

    public void setFreshnessAnalyzerId(String freshnessAnalyzerId) {
        this.freshnessAnalyzerId = freshnessAnalyzerId;
    }

    public String getFruitName() {
        return fruitName;
    }

    public void setFruitName(String fruitName) {
        this.fruitName = fruitName;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getRemainingLife() {
        return remainingLife;
    }

    public void setRemainingLife(String remainingLife) {
        this.remainingLife = remainingLife;
    }

    public float getFreshnessScore() {
        return freshnessScore;
    }

    public void setFreshnessScore(float freshnessScore) {
        this.freshnessScore = freshnessScore;
    }

    // Fruit-specific ideal gas ranges
    private static final Map<String, FruitGasRanges> fruitGasRanges = new HashMap<>();

    static {
        // Apple ideal ranges
        fruitGasRanges.put("Apple", new FruitGasRanges(5, 15, 350, 450, 20, 28, 55, 70));
        fruitGasRanges.put("Banana", new FruitGasRanges(10, 25, 400, 550, 22, 30, 60, 75));
        fruitGasRanges.put("Strawberry", new FruitGasRanges(3, 10, 320, 420, 18, 26, 65, 80));
        fruitGasRanges.put("Orange", new FruitGasRanges(4, 12, 340, 440, 20, 28, 58, 72));
        fruitGasRanges.put("Mango", new FruitGasRanges(8, 20, 380, 520, 24, 32, 62, 78));
    }

    public static int calculateFreshness(String fruit, SensorData sensorData) {
        FruitGasRanges ranges = fruitGasRanges.get(fruit);
        if (ranges == null) {
            ranges = fruitGasRanges.get("Apple"); // Default
        }

        float score = 0;
        int totalParams = 0;

        // Ethylene/Ethanol (MQ-3) - Higher indicates ripening
        float ethanol = sensorData.getEthanol();
        if (ethanol >= ranges.minEthanol && ethanol <= ranges.maxEthanol) {
            score += 25;
        } else if (ethanol < ranges.minEthanol) {
            score += 15; // Under-ripe
        } else {
            score += 5; // Over-ripe
        }
        totalParams += 25;

        // CO2 (MQ-135) - Higher as fruit ripens
        float co2 = sensorData.getCo2();
        if (co2 >= ranges.minCO2 && co2 <= ranges.maxCO2) {
            score += 25;
        } else if (co2 < ranges.minCO2) {
            score += 15;
        } else {
            score += 5;
        }
        totalParams += 25;

        // Temperature
        float temp = sensorData.getTemp();
        if (temp >= ranges.minTemp && temp <= ranges.maxTemp) {
            score += 25;
        } else {
            score += 10;
        }
        totalParams += 25;

        // Humidity
        float humidity = sensorData.getHumidity();
        if (humidity >= ranges.minHumidity && humidity <= ranges.maxHumidity) {
            score += 25;
        } else {
            score += 10;
        }
        totalParams += 25;

        // Calculate percentage
        return (int) ((score / totalParams) * 100);
    }

    public static String getFreshnessStatus(int score) {
        if (score >= 80) return "Fresh";
        if (score >= 60) return "Ripe";
        if (score >= 40) return "Ripe - Use Soon";
        return "Overripe";
    }

    public static String getRemainingLife(int score, String fruit) {
        if (score >= 80) return "4-5 days";
        if (score >= 70) return "3-4 days";
        if (score >= 60) return "2-3 days";
        if (score >= 50) return "1-2 days";
        if (score >= 40) return "0.5-1 days";
        return "Consume immediately";
    }

    public static String getRecommendations(String fruit, int score, SensorData data) {
        StringBuilder recommendations = new StringBuilder();

        if (score >= 80) {
            recommendations.append("✓ ").append(fruit).append(" is fresh!\n");
            recommendations.append("✓ Store in cool, dry place\n");
            recommendations.append("✓ Keep away from direct sunlight");
        } else if (score >= 60) {
            recommendations.append("⚠️ ").append(fruit).append(" is ripe\n");
            recommendations.append("✓ Consume within 2-3 days\n");
            recommendations.append("✓ Refrigerate to extend freshness");
        } else {
            recommendations.append("⚠️ ").append(fruit).append(" is overripe\n");
            recommendations.append("✓ Use immediately in smoothies/baking\n");
            recommendations.append("✓ Check for spoilage before use");
        }

        // Add sensor-based recommendations
        if (data.getEthanol() > 20) {
            recommendations.append("\n⚠️ High ethylene detected - fruit ripening rapidly");
        }
        if (data.getTemp() > 28) {
            recommendations.append("\n⚠️ High temperature - store in cooler location");
        }

        return recommendations.toString();
    }

    // Helper class for fruit gas ranges
    static class FruitGasRanges {
        float minEthanol, maxEthanol;
        float minCO2, maxCO2;
        float minTemp, maxTemp;
        float minHumidity, maxHumidity;

        FruitGasRanges(float minEthanol, float maxEthanol, float minCO2, float maxCO2, float minTemp, float maxTemp, float minHumidity, float maxHumidity) {
            this.minEthanol = minEthanol;
            this.maxEthanol = maxEthanol;
            this.minCO2 = minCO2;
            this.maxCO2 = maxCO2;
            this.minTemp = minTemp;
            this.maxTemp = maxTemp;
            this.minHumidity = minHumidity;
            this.maxHumidity = maxHumidity;
        }
    }
}