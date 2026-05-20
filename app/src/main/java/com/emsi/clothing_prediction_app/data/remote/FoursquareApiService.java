package com.emsi.clothing_prediction_app.data.remote;

import com.emsi.clothing_prediction_app.data.remote.dto.FoursquareResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface FoursquareApiService {

    /**
     * Legacy Places v2 search. Pass {@code null} for {@code query} or {@code categoryId}
     * to omit that query param (Retrofit skips null {@link Query} values).
     */
    @GET("venues/search")
    Call<FoursquareResponse> searchNearby(
            @Query("client_id")     String clientId,
            @Query("client_secret") String clientSecret,
            @Query("v")             String version,
            @Query("ll")            String ll,
            @Query("query")         String query,
            @Query("radius")        Integer radius,
            @Query("limit")         Integer limit,
            @Query("categoryId")    String categoryId,
            @Query("intent")        String intent
    );
}
