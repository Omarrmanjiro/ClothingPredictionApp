package com.emsi.clothing_prediction_app.ui.result;

import com.emsi.clothing_prediction_app.domain.model.ProductInfo;

import java.util.Collections;
import java.util.List;

public class ProductsUiState {
    public final boolean isLoading;
    public final List<ProductInfo> products;
    public final String errorMessage;

    private ProductsUiState(boolean isLoading, List<ProductInfo> products, String errorMessage) {
        this.isLoading = isLoading;
        this.products = products;
        this.errorMessage = errorMessage;
    }

    public static ProductsUiState idle() {
        return new ProductsUiState(false, Collections.emptyList(), null);
    }

    public static ProductsUiState loading() {
        return new ProductsUiState(true, Collections.emptyList(), null);
    }

    public static ProductsUiState success(List<ProductInfo> products) {
        return new ProductsUiState(false, products, null);
    }

    public static ProductsUiState error(String message) {
        return new ProductsUiState(false, Collections.emptyList(), message);
    }
}
