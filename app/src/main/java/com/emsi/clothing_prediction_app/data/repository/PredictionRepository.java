package com.emsi.clothing_prediction_app.data.repository;

import com.emsi.clothing_prediction_app.data.remote.ApiClient;
import com.emsi.clothing_prediction_app.domain.model.Prediction;
import com.emsi.clothing_prediction_app.data.remote.PredictionResponse;
import com.emsi.clothing_prediction_app.utils.Result;

import java.io.File;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;

public class PredictionRepository {

    private final ApiClient apiClient;

    public PredictionRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public Result<Prediction> predictImage(File imageFile) {
        try {
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", imageFile.getName(), requestFile);

            Call<PredictionResponse> call = apiClient.getApiService().predictImage(body);
            Response<PredictionResponse> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                PredictionResponse.PredictionData data = response.body().getPrediction();
                if (data != null) {
                    Prediction prediction = new Prediction(
                            data.getLabel(),
                            data.getConfidence(),
                            data.getCategory(),
                            data.getColor(),
                            data.getGender(),
                            data.getStyle(),
                            data.getSeason(),
                            data.getMaterial(),
                            data.getOccasions(),
                            data.getDescription()
                    );
                    return new Result.Success<>(prediction);
                } else {
                    return new Result.Error<>("Invalid response format from server.");
                }
            } else {
                return new Result.Error<>("Server Error: " + response.code() + " " + response.message());
            }
        } catch (IOException e) {
            return new Result.Error<>("Network Error: Please check your connection.");
        } catch (Exception e) {
            return new Result.Error<>("Unknown Error: " + e.getMessage());
        }
    }
}
