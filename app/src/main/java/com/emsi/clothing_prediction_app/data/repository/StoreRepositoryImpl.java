package com.emsi.clothing_prediction_app.data.repository;

import com.emsi.clothing_prediction_app.BuildConfig;
import com.emsi.clothing_prediction_app.data.remote.FoursquareApiClient;
import com.emsi.clothing_prediction_app.data.remote.dto.FoursquareCategory;
import com.emsi.clothing_prediction_app.data.remote.dto.FoursquarePlace;
import com.emsi.clothing_prediction_app.data.remote.dto.FoursquareResponse;
import com.emsi.clothing_prediction_app.domain.model.Store;
import com.emsi.clothing_prediction_app.utils.Constants;
import com.emsi.clothing_prediction_app.utils.Result;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import retrofit2.Response;

public class StoreRepositoryImpl implements StoreRepository {

    private static final Set<String> APPAREL_CATEGORY_IDS = new HashSet<>(
            Arrays.asList(Constants.FOURSQUARE_APPAREL_CATEGORY_IDS));

    private static final String CLOTHING_STORE_CATEGORY_ID = "4bf58dd8d48988d103951735";

    private final FoursquareApiClient foursquareApiClient;

    public StoreRepositoryImpl(FoursquareApiClient foursquareApiClient) {
        this.foursquareApiClient = foursquareApiClient;
    }

    @Override
    public Result<List<Store>> findNearbyStores(double latitude, double longitude, String keyword) {
        String ll = latitude + "," + longitude;
        int limit = 30;
        int radiusNear = 8000;
        int radiusWide = 25_000;

        if (BuildConfig.FOURSQUARE_CLIENT_ID.isEmpty()
                || BuildConfig.FOURSQUARE_CLIENT_SECRET.isEmpty()) {
            return Result.error(
                    "Foursquare is not configured. Add FOURSQUARE_CLIENT_ID and FOURSQUARE_CLIENT_SECRET to local.properties.",
                    null);
        }

        try {
            List<FoursquarePlace> venues = null;

            // 1–2: Specific query + official “Clothing Store” category (often strict; may return []).
            venues = searchFiltered(ll, keyword, radiusNear, limit, CLOTHING_STORE_CATEGORY_ID);
            if (venues.isEmpty()) {
                venues = searchFiltered(ll, keyword, radiusWide, limit, CLOTHING_STORE_CATEGORY_ID);
            }

            // 3–4: Same query but no categoryId — API matches more broadly; we keep only apparel venues locally.
            if (venues.isEmpty()) {
                venues = searchFiltered(ll, keyword, radiusWide, limit, null);
            }
            if (venues.isEmpty()) {
                venues = searchFiltered(ll, shortenQuery(keyword), radiusWide, limit, null);
            }

            // 5: Generic clothing terms without category.
            if (venues.isEmpty()) {
                venues = searchFiltered(ll, "clothing store", radiusWide, limit, null);
            }
            if (venues.isEmpty()) {
                venues = searchFiltered(ll, "fashion boutique", radiusWide, limit, null);
            }

            // 6: Category-only browse (no query) inside radius.
            if (venues.isEmpty()) {
                venues = searchFiltered(ll, null, radiusWide, limit, CLOTHING_STORE_CATEGORY_ID);
            }

            if (venues.isEmpty()) {
                return Result.success(new ArrayList<>());
            }

            List<Store> stores = mapToStores(venues);
            if (stores.isEmpty()) {
                return Result.error("No stores found matching your item nearby.", null);
            }
            return Result.success(stores);

        } catch (IOException e) {
            return Result.error("No internet connection. Please check your network.", e);
        } catch (Exception e) {
            return Result.error("Unexpected error while searching stores: " + e.getMessage(), e);
        }
    }

    /** Calls Foursquare and applies {@link #filterApparelVenues(List)}. */
    private List<FoursquarePlace> searchFiltered(
            String ll, String query, int radius, int limit, String categoryId) throws IOException {

        List<FoursquarePlace> raw = fetchVenuesRaw(ll, query, radius, limit, categoryId);
        return filterApparelVenues(raw);
    }

    private List<FoursquarePlace> fetchVenuesRaw(
            String ll, String query, int radius, int limit, String categoryId) throws IOException {

        Response<FoursquareResponse> response = foursquareApiClient
                .getFoursquareApiService()
                .searchNearby(
                        BuildConfig.FOURSQUARE_CLIENT_ID,
                        BuildConfig.FOURSQUARE_CLIENT_SECRET,
                        Constants.FOURSQUARE_API_VERSION,
                        ll,
                        query,
                        radius,
                        limit,
                        categoryId,
                        "browse")
                .execute();

        if (!response.isSuccessful() || response.body() == null || response.body().response == null) {
            return new ArrayList<>();
        }
        List<FoursquarePlace> venues = response.body().response.venues;
        return venues != null ? venues : new ArrayList<>();
    }

    private String shortenQuery(String keyword) {
        if (keyword == null) {
            return "clothing";
        }
        String k = keyword.replace(" clothing", "").trim();
        if (k.isEmpty()) {
            return "clothing store";
        }
        String[] parts = k.split("\\s+");
        if (parts.length <= 1) {
            return k;
        }
        return parts[parts.length - 1] + " store";
    }

    private List<Store> mapToStores(List<FoursquarePlace> results) {
        List<Store> stores = new ArrayList<>();
        for (FoursquarePlace place : results) {
            if (place.location == null) continue;

            double placeLat = (place.location.lat != null) ? place.location.lat : 0.0;
            double placeLng = (place.location.lng != null) ? place.location.lng : 0.0;
            float distanceMeters = (place.location.distance != null)
                    ? place.location.distance.floatValue() : 0.0f;

            boolean isOpen = true;
            double rating = 0.0;

            String name = (place.name != null) ? place.name : "Unknown store";

            String vicinity = "";
            if (place.location.formattedAddress != null && !place.location.formattedAddress.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < place.location.formattedAddress.size(); i++) {
                    sb.append(place.location.formattedAddress.get(i));
                    if (i < place.location.formattedAddress.size() - 1) {
                        sb.append(", ");
                    }
                }
                vicinity = sb.toString();
            } else if (place.location.address != null) {
                vicinity = place.location.address;
            }

            stores.add(new Store(
                    name,
                    vicinity,
                    distanceMeters,
                    isOpen,
                    rating,
                    placeLat,
                    placeLng
            ));
        }
        return stores;
    }

    private List<FoursquarePlace> filterApparelVenues(List<FoursquarePlace> venues) {
        if (venues == null || venues.isEmpty()) {
            return new ArrayList<>();
        }
        List<FoursquarePlace> out = new ArrayList<>();
        for (FoursquarePlace p : venues) {
            if (isApparelVenue(p)) {
                out.add(p);
            }
        }
        return out;
    }

    /**
     * True only for venues likely to sell clothes.
     *
     * <p>If Foursquare attaches categories and none match {@link Constants#FOURSQUARE_APPAREL_CATEGORY_IDS},
     * the venue is rejected (avoid cafés/markets/etc. passing on name similarity).
     *
     * <p>If categories are missing (some responses strip them), we fall back to the store name /
     * known fashion-retail cues.
     */
    private boolean isApparelVenue(FoursquarePlace place) {
        if (place == null) {
            return false;
        }
        boolean hasCategories = place.categories != null && !place.categories.isEmpty();
        if (hasCategories) {
            for (FoursquareCategory cat : place.categories) {
                if (cat != null && cat.id != null && APPAREL_CATEGORY_IDS.contains(cat.id)) {
                    return true;
                }
            }
            return false;
        }
        return nameLooksLikeClothingRetail(place.name);
    }

    /** Used only when {@link FoursquarePlace#categories} is empty in the payload. */
    private boolean nameLooksLikeClothingRetail(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        for (String brand : Constants.SUPPORTED_BRANDS) {
            if (matchesBrand(lower, brand)) {
                return true;
            }
        }
        String[] cues = {"clothing", "clothier", "fashion", "apparel",
                "boutique", "outfitters", "menswear", "womenswear",
                "women's wear", "sportswear", "streetwear",
                "denim", "tailoring", "tailors",
                "lingerie", "underwear", "swimsuit"};
        return containsAny(lower, cues);
    }

    private static boolean matchesBrand(String lowerStoreName, String brand) {
        String b = brand.toLowerCase(Locale.ROOT);
        if (lowerStoreName.contains(b)) {
            return true;
        }
        if (b.contains("&")) {
            String spelledOut = b.replace("&", " and ");
            return lowerStoreName.contains(spelledOut);
        }
        return false;
    }

    private static boolean containsAny(String haystack, String[] needles) {
        for (String n : needles) {
            if (!n.isEmpty() && haystack.contains(n)) {
                return true;
            }
        }
        return false;
    }
}
