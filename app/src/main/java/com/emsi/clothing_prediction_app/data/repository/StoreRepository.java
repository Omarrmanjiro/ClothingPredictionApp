package com.emsi.clothing_prediction_app.data.repository;

import com.emsi.clothing_prediction_app.domain.model.Store;
import com.emsi.clothing_prediction_app.utils.Result;

import java.util.List;

/**
 * Repository interface for nearby store searches.
 *
 * <p>Abstracts the data source (Google Places API) from the domain layer,
 * making the use-case testable with a mock implementation.
 */
public interface StoreRepository {

    /**
     * Searches for clothing stores near the given coordinates.
     *
     * @param latitude  User's current latitude.
     * @param longitude User's current longitude.
     * @param keyword   Search keyword derived from the predicted clothing label
     *                  (e.g. {@code "T-shirt store"}).
     * @return A {@link Result} wrapping the list of {@link Store} objects, or an error.
     */
    Result<List<Store>> findNearbyStores(double latitude, double longitude, String keyword);
}
