package com.emsi.clothing_prediction_app.domain.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Prediction {

    @SerializedName("prediction")
    private String prediction;

    @SerializedName("confidence")
    private double confidence;

    private String category;
    private String color;
    private String gender;
    private String style;
    private String season;
    private String material;
    private List<String> occasions;
    private String description;

    public Prediction(String prediction, double confidence, String category, String color, String gender, String style, String season, String material, List<String> occasions, String description) {
        this.prediction = prediction;
        this.confidence = confidence;
        this.category = category;
        this.color = color;
        this.gender = gender;
        this.style = style;
        this.season = season;
        this.material = material;
        this.occasions = occasions;
        this.description = description;
    }

    public String getPrediction() {
        return prediction;
    }

    public double getConfidence() {
        return confidence;
    }

    public String getCategory() {
        return category;
    }

    public String getColor() {
        return color;
    }

    public String getGender() {
        return gender;
    }

    public String getStyle() {
        return style;
    }

    public String getSeason() {
        return season;
    }

    public String getMaterial() {
        return material;
    }

    public List<String> getOccasions() {
        return occasions;
    }

    public String getDescription() {
        return description;
    }
}
