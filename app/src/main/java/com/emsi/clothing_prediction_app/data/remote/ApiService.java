package com.emsi.clothing_prediction_app.data.remote;

import com.emsi.clothing_prediction_app.domain.model.Prediction;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    @Multipart
    @POST(com.emsi.clothing_prediction_app.utils.Constants.PREDICT_ENDPOINT)
    Call<PredictionResponse> predictImage(@Part MultipartBody.Part file);
}
