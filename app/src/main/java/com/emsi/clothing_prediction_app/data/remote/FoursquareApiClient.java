package com.emsi.clothing_prediction_app.data.remote;

import com.emsi.clothing_prediction_app.utils.Constants;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class FoursquareApiClient {

    private static volatile FoursquareApiClient instance;
    private final FoursquareApiService apiService;

    private FoursquareApiClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(Constants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(Constants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.FOURSQUARE_BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(FoursquareApiService.class);
    }

    public static FoursquareApiClient getInstance() {
        if (instance == null) {
            synchronized (FoursquareApiClient.class) {
                if (instance == null) {
                    instance = new FoursquareApiClient();
                }
            }
        }
        return instance;
    }

    public FoursquareApiService getFoursquareApiService() {
        return apiService;
    }
}
