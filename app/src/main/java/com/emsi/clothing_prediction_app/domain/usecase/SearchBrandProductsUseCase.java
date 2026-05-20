package com.emsi.clothing_prediction_app.domain.usecase;

import com.emsi.clothing_prediction_app.data.repository.BrandRepository;
import com.emsi.clothing_prediction_app.domain.model.ProductInfo;
import com.emsi.clothing_prediction_app.domain.model.Store;
import com.emsi.clothing_prediction_app.utils.Result;

import java.util.List;

public class SearchBrandProductsUseCase {
    private final BrandRepository brandRepository;

    public SearchBrandProductsUseCase(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    public Result<List<ProductInfo>> execute(List<Store> stores, String category, String color, String gender, String style) {
        return brandRepository.searchBrandProducts(stores, category, color, gender, style);
    }
}
