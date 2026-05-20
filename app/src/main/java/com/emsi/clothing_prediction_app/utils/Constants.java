package com.emsi.clothing_prediction_app.utils;

/**
 * Application-wide constants.
 * Keep all magic strings/numbers here to make them easy to tune.
 */
public final class Constants {

    private Constants() { /* utility class */ }

    // ── Clothing Prediction API ──────────────────────────────────────────────
    // Use http://10.0.2.2:8000/ for Android Emulator, or your IPv4 for a real device.
    public static final String BASE_URL = "http://10.132.179.245:8000/";
    public static final String PREDICT_ENDPOINT = "predict";

    // ── Foursquare REST API ───────────────────────────────────────────────
    public static final String FOURSQUARE_BASE_URL = "https://api.foursquare.com/v2/";
    /** API version (yyyyMMdd). Update when verifying responses against current docs. */
    public static final String FOURSQUARE_API_VERSION = "20230801";

    // ── Networking timeouts (seconds) ────────────────────────────────────────
    public static final int CONNECT_TIMEOUT_SECONDS = 30;
    public static final int READ_TIMEOUT_SECONDS    = 30;
    public static final int WRITE_TIMEOUT_SECONDS   = 30;

    // ── Image constraints ────────────────────────────────────────────────────
    public static final int MAX_IMAGE_DIMENSION  = 1920;
    public static final int MAX_IMAGE_SIZE_BYTES = 2 * 1024 * 1024; // 2 MB

    // ── Intent extra keys ────────────────────────────────────────────────────
    public static final String EXTRA_PREDICTION  = "PREDICTION";
    public static final String EXTRA_CONFIDENCE  = "CONFIDENCE";
    public static final String EXTRA_IMAGE_PATH  = "IMAGE_PATH";

    // ── Supported Brands ─────────────────────────────────────────────────────
    public static final String[] SUPPORTED_BRANDS = {
            "Zara", "H&M", "Bershka", "Pull&Bear", "Adidas", "Nike", "LC Waikiki", "Stradivarius", "Mango"
    };

    /**
     * Foursquare Places API v2 category IDs for venues that typically sell garments.
     */
    public static final String[] FOURSQUARE_APPAREL_CATEGORY_IDS = {
            "4bf58dd8d48988d103951735", // Clothing Store
            "4bf58dd8d48988d104951735", // Women's Store
            "4bf58dd8d48988d105951735", // Men's Store
            "4bf58dd8d48988d107951735", // Shoe Store
            "4bf58dd8d48988d115951735", // Boutique
            "4bf58dd8d48988d1f2941735", // Sporting Goods Shop
            "4bf58dd8d48988d1f6941735", // Department Store
    };
}
