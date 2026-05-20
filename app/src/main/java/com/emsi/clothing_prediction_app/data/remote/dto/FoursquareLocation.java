package com.emsi.clothing_prediction_app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class FoursquareLocation {
    @SerializedName("address")
    public String address;

    @SerializedName("lat")
    public Double lat;

    @SerializedName("lng")
    public Double lng;

    @SerializedName("distance")
    public Integer distance;

    @SerializedName("formattedAddress")
    public java.util.List<String> formattedAddress;
}
