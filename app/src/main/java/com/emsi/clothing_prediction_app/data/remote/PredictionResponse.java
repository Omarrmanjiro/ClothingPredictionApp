package com.emsi.clothing_prediction_app.data.remote;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PredictionResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("prediction")
    private PredictionData prediction;

    public boolean isSuccess() {
        return success;
    }

    public PredictionData getPrediction() {
        return prediction;
    }

    public static class PredictionData {
        @SerializedName("label")
        private String label;

        @SerializedName("confidence")
        private double confidence;

        @SerializedName("category")
        private String category;

        @SerializedName("color")
        private String color;

        @SerializedName("gender")
        private String gender;

        @SerializedName("style")
        private String style;

        @SerializedName("season")
        private String season;

        @SerializedName("material")
        private String material;

        @SerializedName("occasions")
        private List<String> occasions;

        @SerializedName("description")
        private String description;

        public String getLabel() {
            return label;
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
}
