package com.emsi.clothing_prediction_app.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class FoursquarePlace {
    @SerializedName("id")
    public String id;

    @SerializedName("name")
    public String name;

    @SerializedName("location")
    public FoursquareLocation location;

    @SerializedName("categories")
    public List<FoursquareCategory> categories;

    // v2 search usually doesn't include rating/hours in the basic search result
    // unless you use 'premium' endpoints or specific queries.
    // For simplicity, we'll stick to basic fields.
}
