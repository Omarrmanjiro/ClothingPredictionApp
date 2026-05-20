package com.emsi.clothing_prediction_app.data.remote.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FoursquareResponse {
    @SerializedName("response")
    public FoursquareResponseBody response;

    public static class FoursquareResponseBody {
        @SerializedName("venues")
        public List<FoursquarePlace> venues;
    }
}
