package com.emsi.clothing_prediction_app.data.repository;

import com.emsi.clothing_prediction_app.domain.model.ProductInfo;
import com.emsi.clothing_prediction_app.domain.model.Store;
import com.emsi.clothing_prediction_app.utils.Constants;
import com.emsi.clothing_prediction_app.utils.Result;

import java.util.ArrayList;
import java.util.List;

public class BrandRepository {

    private boolean matchesSupportedBrand(String extractedBrand) {
        for (String supported : Constants.SUPPORTED_BRANDS) {
            if (supported.equalsIgnoreCase(extractedBrand)) {
                return true;
            }
        }
        return false;
    }

    public Result<List<ProductInfo>> searchBrandProducts(List<Store> stores, String category, String color, String gender, String style) {
        List<ProductInfo> products = new ArrayList<>();
        
        // Mocking product search inside each nearby brand store
        for (Store store : stores) {
            String brand = extractBrandName(store.getName());
            if (!matchesSupportedBrand(brand)) {
                continue;
            }
            
            // Create a mock product matching the attributes for this brand
            String productName = style + " " + color + " " + category;
            if (!gender.equalsIgnoreCase("unisex")) {
                productName = gender + "'s " + productName;
            }
            
            // Mock price and image based on brand
            double price = getMockPrice(brand, category);
            // Use a better placeholder service for fashion items
            String mockImageUrl = "https://loremflickr.com/400/400/" + category.toLowerCase().replace(" ", "") + ",clothing/all";
            String mockProductUrl = "https://www." + brand.toLowerCase().replace(" ", "").replace("&", "") + ".com/search?q=" + productName.replace(" ", "+");

            products.add(new ProductInfo(
                    brand + " " + productName,
                    mockImageUrl,
                    price,
                    store.getDistanceMeters(),
                    mockProductUrl,
                    brand
            ));
        }
        
        return Result.success(products);
    }

    private String extractBrandName(String storeName) {
        String lower = storeName.toLowerCase();
        if (lower.contains("h&m")) return "H&M";
        if (lower.contains("zara")) return "Zara";
        if (lower.contains("bershka")) return "Bershka";
        if (lower.contains("pull&bear") || lower.contains("pull and bear")) return "Pull&Bear";
        if (lower.contains("adidas")) return "Adidas";
        if (lower.contains("nike")) return "Nike";
        if (lower.contains("lc waikiki")) return "LC Waikiki";
        if (lower.contains("stradivarius")) return "Stradivarius";
        if (lower.contains("mango")) return "Mango";
        return storeName; // Default to full name
    }

    private double getMockPrice(String brand, String category) {
        String cat = category.toLowerCase();
        double price = 24.99; // Default T-shirt/Base price
        
        if (cat.contains("jacket") || cat.contains("coat")) price = 69.90;
        else if (cat.contains("hoodie") || cat.contains("sweater")) price = 39.90;
        else if (cat.contains("sneakers") || cat.contains("shoes")) price = 89.00;
        else if (cat.contains("jeans") || cat.contains("pants")) price = 45.00;
        
        // Brand modifiers
        if (brand.equalsIgnoreCase("Zara")) price += 10.00;
        if (brand.equalsIgnoreCase("Nike") || brand.equalsIgnoreCase("Adidas")) price += 25.00;
        if (brand.equalsIgnoreCase("H&M") || brand.equalsIgnoreCase("LC Waikiki")) price -= 5.00;
        
        return price;
    }
}
