package com.emsi.clothing_prediction_app.domain.usecase;

import com.emsi.clothing_prediction_app.data.repository.StoreRepository;
import com.emsi.clothing_prediction_app.domain.model.Store;
import com.emsi.clothing_prediction_app.utils.Result;

import java.util.List;

/**
 * Use-case: find clothing stores near the user that sell the detected item type.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Build a search keyword from category, color, gender, and style.</li>
 *   <li>Validate input parameters before calling the repository.</li>
 *   <li>Delegate network I/O to {@link StoreRepository}.</li>
 * </ul>
 *
 * <p>Must be called on a background thread — the underlying repository
 * call is synchronous (Retrofit {@code .execute()}).
 */
public class FindNearbyStoresUseCase {

    private final StoreRepository storeRepository;

    /**
     * Constructs the use-case with manual dependency injection.
     *
     * @param storeRepository The repository abstraction for nearby store data.
     */
    public FindNearbyStoresUseCase(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    /**
     * Executes the search using the predicted garment context so Foursquare gets a
     * specific query (not just generic “clothing store”).
     *
     * @param latitude  User's current latitude.
     * @param longitude User's current longitude.
     * @param category  Garment category (e.g. dress, T-shirt).
     * @param color     Dominant color (optional).
     * @param gender    men's / women's / unisex (optional).
     * @param style     Style hint (optional).
     */
    public Result<List<Store>> execute(double latitude, double longitude,
                                         String category, String color, String gender, String style) {
        if (category == null || category.trim().isEmpty()) {
            return Result.error("Category is missing.", null);
        }

        String keyword = buildSearchQuery(category, color, gender, style);
        return storeRepository.findNearbyStores(latitude, longitude, keyword);
    }

    /**
     * Builds a concise venue-search query: gender/style/color + garment type.
     * Slash labels (e.g. {@code T-shirt/top}) use only the first segment.
     */
    private String buildSearchQuery(String category, String color, String gender, String style) {
        String cleaned = category.split("/")[0].trim();
        StringBuilder q = new StringBuilder();

        if (gender != null && !gender.trim().isEmpty()
                && !gender.trim().equalsIgnoreCase("unisex")) {
            q.append(gender.trim()).append(' ');
        }
        if (style != null && !style.trim().isEmpty()) {
            q.append(style.trim()).append(' ');
        }
        if (color != null && !color.trim().isEmpty()) {
            q.append(color.trim()).append(' ');
        }
        q.append(cleaned);

        String query = q.toString().trim();
        return query + " clothing";
    }
}
