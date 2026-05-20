package com.emsi.clothing_prediction_app.ui.main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.emsi.clothing_prediction_app.domain.model.Prediction;
import com.emsi.clothing_prediction_app.domain.usecase.PredictImageUseCase;
import com.emsi.clothing_prediction_app.utils.Result;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainViewModel extends ViewModel {

    private final PredictImageUseCase predictImageUseCase;
    private final MutableLiveData<MainUiState> uiState = new MutableLiveData<>(MainUiState.idle());
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public MainViewModel(PredictImageUseCase predictImageUseCase) {
        this.predictImageUseCase = predictImageUseCase;
    }

    public LiveData<MainUiState> getUiState() {
        return uiState;
    }

    public void analyzeImage(File imageFile) {
        uiState.postValue(MainUiState.loading());

        executorService.execute(() -> {
            Result<Prediction> result = predictImageUseCase.execute(imageFile);

            if (result instanceof Result.Success) {
                Prediction prediction = ((Result.Success<Prediction>) result).data;
                uiState.postValue(MainUiState.success(prediction));
            } else if (result instanceof Result.Error) {
                String errorMsg = ((Result.Error<Prediction>) result).message;
                uiState.postValue(MainUiState.error(errorMsg));
            }
        });
    }

    public void resetState() {
        uiState.setValue(MainUiState.idle());
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
