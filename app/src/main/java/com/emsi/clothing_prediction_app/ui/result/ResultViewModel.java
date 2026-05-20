package com.emsi.clothing_prediction_app.ui.result;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.emsi.clothing_prediction_app.domain.model.ProductInfo;
import com.emsi.clothing_prediction_app.domain.model.Store;
import com.emsi.clothing_prediction_app.domain.usecase.FindNearbyStoresUseCase;
import com.emsi.clothing_prediction_app.domain.usecase.SearchBrandProductsUseCase;
import com.emsi.clothing_prediction_app.utils.Result;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ViewModel for {@link ResultActivity}.
 *
 * <p>Survives configuration changes (rotation) and drives two independent
 * LiveData streams:
 * <ul>
 *   <li>{@link #storesState} — lifecycle of the nearby-store search</li>
 * </ul>
 *
 * <p>Network calls are dispatched to a single-thread {@link ExecutorService}
 * so the UI thread is never blocked.
 */
public class ResultViewModel extends ViewModel {

    private final FindNearbyStoresUseCase findNearbyStoresUseCase;
    private final SearchBrandProductsUseCase searchBrandProductsUseCase;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<StoresUiState> storesState =
            new MutableLiveData<>(StoresUiState.idle());

    private final MutableLiveData<ProductsUiState> productsState =
            new MutableLiveData<>(ProductsUiState.idle());

    /**
     * Constructs the ViewModel with manual dependency injection.
     *
     * @param findNearbyStoresUseCase Use-case for the nearby store search.
     */
    public ResultViewModel(FindNearbyStoresUseCase findNearbyStoresUseCase, SearchBrandProductsUseCase searchBrandProductsUseCase) {
        this.findNearbyStoresUseCase = findNearbyStoresUseCase;
        this.searchBrandProductsUseCase = searchBrandProductsUseCase;
    }

    /** Observable state for the nearby stores section. */
    public LiveData<StoresUiState> getStoresState() {
        return storesState;
    }

    /** Observable state for the product recommendations section. */
    public LiveData<ProductsUiState> getProductsState() {
        return productsState;
    }

    /**
     * Triggers a nearby store search.
     *
     * <p>Posts {@link StoresUiState#loading()} immediately, then dispatches
     * the network call to the background executor. The result is posted back
     * via {@link MutableLiveData#postValue}.
     *
     * @param latitude        User's current latitude.
     * @param longitude       User's current longitude.
     * @param category        Clothing category (e.g. "T-shirt").
     * @param color           Clothing color.
     * @param gender          Clothing gender.
     * @param style           Clothing style.
     */
    public void findNearbyStoresAndProducts(double latitude, double longitude, String category, String color, String gender, String style) {
        storesState.setValue(StoresUiState.loading());
        productsState.setValue(ProductsUiState.loading());

        executor.execute(() -> {
            Result<List<Store>> storeResult =
                    findNearbyStoresUseCase.execute(latitude, longitude, category, color, gender, style);

            if (storeResult instanceof Result.Success) {
                List<Store> stores = ((Result.Success<List<Store>>) storeResult).data;
                storesState.postValue(StoresUiState.success(stores));

                if (stores == null || stores.isEmpty()) {
                    productsState.postValue(ProductsUiState.success(new ArrayList<>()));
                    return;
                }

                Result<List<ProductInfo>> productResult =
                        searchBrandProductsUseCase.execute(stores, category, color, gender, style);

                if (productResult instanceof Result.Success) {
                    productsState.postValue(ProductsUiState.success(((Result.Success<List<ProductInfo>>) productResult).data));
                } else {
                    productsState.postValue(ProductsUiState.error("Failed to fetch products."));
                }
            } else if (storeResult instanceof Result.Error) {
                String msg = ((Result.Error<List<Store>>) storeResult).message;
                storesState.postValue(StoresUiState.error(msg));
                productsState.postValue(ProductsUiState.error("Cannot search products without nearby stores."));
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
