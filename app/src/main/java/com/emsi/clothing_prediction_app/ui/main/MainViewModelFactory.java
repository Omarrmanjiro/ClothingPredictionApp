package com.emsi.clothing_prediction_app.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.emsi.clothing_prediction_app.domain.usecase.PredictImageUseCase;

public class MainViewModelFactory implements ViewModelProvider.Factory {

    private final PredictImageUseCase useCase;

    public MainViewModelFactory(PredictImageUseCase useCase) {
        this.useCase = useCase;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(MainViewModel.class)) {
            return (T) new MainViewModel(useCase);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
