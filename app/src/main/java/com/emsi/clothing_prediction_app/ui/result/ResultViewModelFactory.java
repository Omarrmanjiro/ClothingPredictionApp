package com.emsi.clothing_prediction_app.ui.result;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.emsi.clothing_prediction_app.domain.usecase.FindNearbyStoresUseCase;
import com.emsi.clothing_prediction_app.domain.usecase.SearchBrandProductsUseCase;

/**
 * Factory that constructs {@link ResultViewModel} with its required dependencies.
 *
 * <p>Required because {@link ResultViewModel} takes constructor arguments that
 * the default {@link ViewModelProvider} cannot supply automatically.
 */
public class ResultViewModelFactory implements ViewModelProvider.Factory {

    private final FindNearbyStoresUseCase findNearbyStoresUseCase;
    private final SearchBrandProductsUseCase searchBrandProductsUseCase;

    public ResultViewModelFactory(FindNearbyStoresUseCase findNearbyStoresUseCase, SearchBrandProductsUseCase searchBrandProductsUseCase) {
        this.findNearbyStoresUseCase = findNearbyStoresUseCase;
        this.searchBrandProductsUseCase = searchBrandProductsUseCase;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(ResultViewModel.class)) {
            return (T) new ResultViewModel(findNearbyStoresUseCase, searchBrandProductsUseCase);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
