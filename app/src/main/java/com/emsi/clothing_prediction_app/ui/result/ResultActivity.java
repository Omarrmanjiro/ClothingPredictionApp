package com.emsi.clothing_prediction_app.ui.result;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.emsi.clothing_prediction_app.R;
import com.emsi.clothing_prediction_app.data.remote.FoursquareApiClient;
import com.emsi.clothing_prediction_app.data.repository.BrandRepository;
import com.emsi.clothing_prediction_app.data.repository.StoreRepositoryImpl;
import com.emsi.clothing_prediction_app.databinding.ActivityResultBinding;
import com.emsi.clothing_prediction_app.domain.usecase.FindNearbyStoresUseCase;
import com.emsi.clothing_prediction_app.domain.usecase.SearchBrandProductsUseCase;
import com.emsi.clothing_prediction_app.ui.main.MainActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.snackbar.Snackbar;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;
import android.preference.PreferenceManager;

/**
 * Displays the AI prediction result and, on demand, a list of nearby stores
 * that carry the detected clothing type.
 *
 * <p>Survives rotation — all state lives in {@link ResultViewModel}.
 */
public class ResultActivity extends AppCompatActivity {

    private ActivityResultBinding binding;
    private ResultViewModel viewModel;
    private StoreAdapter storeAdapter;
    private ProductAdapter productAdapter;

    private FusedLocationProviderClient fusedLocationClient;
    private MapView mapView;
    private MyLocationNewOverlay locationOverlay;
    private Polyline currentRoute;
    private GeoPoint userLocation;

    /** Extracted attributes passed from MainActivity. */
    private String category;
    private String color;
    private String gender;
    private String style;

    // ── Location permission launcher ─────────────────────────────────────────
    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            fetchLocationAndSearch();
                        } else {
                            Snackbar.make(binding.getRoot(),
                                    "Location permission needed to find nearby stores.",
                                    Snackbar.LENGTH_LONG).show();
                        }
                    });

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityResultBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupViewModel();
        readIntentExtras();
        setupRecyclerView();
        setupButtons();
        observeStoresState();
        observeProductsState();
        initMap();
    }

    // ── Setup helpers ─────────────────────────────────────────────────────────

    private void setupViewModel() {
        // Manual DI
        StoreRepositoryImpl storeRepo = new StoreRepositoryImpl(FoursquareApiClient.getInstance());
        BrandRepository brandRepo = new BrandRepository();
        
        FindNearbyStoresUseCase storesUseCase = new FindNearbyStoresUseCase(storeRepo);
        SearchBrandProductsUseCase productsUseCase = new SearchBrandProductsUseCase(brandRepo);
        
        viewModel = new ViewModelProvider(this, new ResultViewModelFactory(storesUseCase, productsUseCase))
                .get(ResultViewModel.class);
    }

    private void readIntentExtras() {
        Intent intent = getIntent();
        String prediction = intent.getStringExtra("PREDICTION");
        double confidence = intent.getDoubleExtra("CONFIDENCE", 0.0);
        String category = intent.getStringExtra("CATEGORY");
        String color = intent.getStringExtra("COLOR");
        String gender = intent.getStringExtra("GENDER");
        String style = intent.getStringExtra("STYLE");
        String season = intent.getStringExtra("SEASON");
        String material = intent.getStringExtra("MATERIAL");
        String imagePath = intent.getStringExtra("IMAGE_PATH");
        java.util.ArrayList<String> occasions = intent.getStringArrayListExtra("OCCASIONS");
        String description = intent.getStringExtra("DESCRIPTION");

        if (prediction != null) {
            this.category = category;
            this.color = color;
            this.gender = gender;
            this.style = style;
            
            binding.tvPrediction.setText(prediction);
            binding.tvConfidence.setText(getString(R.string.result_confidence, confidence));
            binding.progressBarConfidence.setProgress((int) confidence);

            binding.tvCategory.setText(category != null ? getString(R.string.result_category, category) : "");
            binding.tvColor.setText(color != null ? getString(R.string.result_color, color) : "");
            binding.tvSeason.setText(season != null ? getString(R.string.result_season, season) : "");
            binding.tvMaterial.setText(material != null ? getString(R.string.result_material, material) : "");
            binding.tvGender.setText(gender != null ? getString(R.string.result_gender, gender) : "");
            binding.tvStyle.setText(style != null ? getString(R.string.result_style, style) : "");
            populateOccasions(occasions);
            showDescription(description);
        } else {
            binding.tvPrediction.setText(R.string.result_prediction_failed);
            binding.tvConfidence.setText(R.string.result_confidence_zero);
            binding.progressBarConfidence.setProgress(0);

            binding.tvCategory.setText("");
            binding.tvColor.setText("");
            binding.tvSeason.setText("");
            binding.tvMaterial.setText("");
            binding.tvGender.setText("");
            binding.tvStyle.setText("");
            populateOccasions(null);
            showDescription(null);
        }

        if (imagePath != null) {
            Glide.with(this).load(new File(imagePath)).into(binding.ivResultImage);
        }
    }

    // ── AI Occasion Classifier ────────────────────────────────────────────────

    private void populateOccasions(java.util.List<String> occasions) {
        if (occasions == null || occasions.isEmpty()) {
            binding.cardOccasion.setVisibility(View.GONE);
            return;
        }
        binding.cardOccasion.setVisibility(View.VISIBLE);
        binding.llOccasionList.removeAllViews();

        // Icon map for known occasion types
        java.util.Map<String, String> iconMap = new java.util.HashMap<>();
        iconMap.put("Casual",  "👕");
        iconMap.put("Formal",  "👔");
        iconMap.put("Sport",   "🏃");
        iconMap.put("Beach",   "🏖️");
        iconMap.put("Party",   "🎉");
        iconMap.put("Work",    "💼");
        iconMap.put("Outdoor", "🌲");

        int[] badgeColors = {
            0xFF1A73E8, // blue
            0xFF0F9D58, // green
            0xFFE91E63, // pink
            0xFFFF6D00, // orange
            0xFF6200EE, // purple
        };

        for (int i = 0; i < occasions.size(); i++) {
            String entry = occasions.get(i); // e.g. "Casual: Great for everyday..."
            int colonIdx = entry.indexOf(":");
            String occasionName = colonIdx > 0 ? entry.substring(0, colonIdx).trim() : entry;
            String reason        = colonIdx > 0 ? entry.substring(colonIdx + 1).trim() : "";
            String icon = iconMap.containsKey(occasionName) ? iconMap.get(occasionName) : "✨";

            // Outer row container
            android.widget.LinearLayout row = new android.widget.LinearLayout(this);
            row.setOrientation(android.widget.LinearLayout.VERTICAL);
            android.widget.LinearLayout.LayoutParams rowParams =
                new android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) rowParams.topMargin = (int)(12 * getResources().getDisplayMetrics().density);
            row.setLayoutParams(rowParams);

            // Badge row (icon + occasion name pill)
            android.widget.LinearLayout badgeRow = new android.widget.LinearLayout(this);
            badgeRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            badgeRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

            android.widget.TextView badge = new android.widget.TextView(this);
            badge.setText(icon + " " + occasionName);
            badge.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13f);
            badge.setTextColor(android.graphics.Color.WHITE);
            badge.setTypeface(null, android.graphics.Typeface.BOLD);
            int colorIdx = i % badgeColors.length;
            android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
            pill.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            pill.setCornerRadius(32 * getResources().getDisplayMetrics().density);
            pill.setColor(badgeColors[colorIdx]);
            badge.setBackground(pill);
            int phPx = (int)(14 * getResources().getDisplayMetrics().density);
            int pvPx = (int)(5  * getResources().getDisplayMetrics().density);
            badge.setPadding(phPx, pvPx, phPx, pvPx);
            badgeRow.addView(badge);
            row.addView(badgeRow);

            // Reason text
            if (!reason.isEmpty()) {
                android.widget.TextView reasonView = new android.widget.TextView(this);
                reasonView.setText(reason);
                reasonView.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);
                reasonView.setTextColor(resolveAttrColor(android.R.attr.textColorSecondary));
                android.widget.LinearLayout.LayoutParams rp =
                    new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
                rp.topMargin = (int)(4 * getResources().getDisplayMetrics().density);
                reasonView.setLayoutParams(rp);
                row.addView(reasonView);
            }

            binding.llOccasionList.addView(row);
        }
    }

    private void showDescription(String text) {
        if (text == null || text.trim().isEmpty()) {
            binding.cardDescription.setVisibility(View.GONE);
            return;
        }
        binding.cardDescription.setVisibility(View.VISIBLE);
        binding.tvDescription.setText(text.trim());
    }

    /** Resolve a theme color attribute to an ARGB int. */
    private int resolveAttrColor(int attrResId) {
        android.util.TypedValue typedValue = new android.util.TypedValue();
        getTheme().resolveAttribute(attrResId, typedValue, true);
        return typedValue.data;
    }

    private void initMap() {
        mapView = binding.mapView;
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            setupLocationOverlay();
        }
    }

    private void setupLocationOverlay() {
        locationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(this), mapView);
        locationOverlay.enableMyLocation();
        mapView.getOverlays().add(locationOverlay);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    private void setupRecyclerView() {
        storeAdapter = new StoreAdapter();
        binding.rvStores.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        binding.rvStores.setAdapter(storeAdapter);
        binding.rvStores.setNestedScrollingEnabled(false);

        productAdapter = new ProductAdapter();
        binding.rvProducts.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        binding.rvProducts.setAdapter(productAdapter);
        binding.rvProducts.setNestedScrollingEnabled(false);
        
        productAdapter.setOnProductClickListener(product -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(product.getProductUrl()));
            startActivity(browserIntent);
        });
    }

    private void setupButtons() {
        // finish() pops back to MainActivity which already reset its preview on SUCCESS
        binding.btnNewScan.setOnClickListener(v -> finish());

        binding.btnRetry.setOnClickListener(v -> finish());

        binding.btnFindStores.setOnClickListener(v -> requestLocationAndSearch());
    }

    // ── LiveData observation ──────────────────────────────────────────────────

    private void observeStoresState() {
        viewModel.getStoresState().observe(this, state -> {
            switch (state.getState()) {
                case IDLE:
                    binding.storesLoadingBar.setVisibility(View.GONE);
                    binding.tvStoresHeader.setVisibility(View.GONE);
                    binding.rvStores.setVisibility(View.GONE);
                    binding.tvStoresError.setVisibility(View.GONE);
                    break;

                case LOADING:
                    binding.btnFindStores.setEnabled(false);
                    binding.storesLoadingBar.setVisibility(View.VISIBLE);
                    binding.tvStoresHeader.setText(getString(R.string.result_stores_searching,
                            userLocation != null ? userLocation.getLatitude() : 0.0,
                            userLocation != null ? userLocation.getLongitude() : 0.0));
                    binding.tvStoresHeader.setVisibility(View.VISIBLE);
                    binding.rvStores.setVisibility(View.GONE);
                    binding.tvStoresError.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    binding.btnFindStores.setEnabled(true);
                    binding.storesLoadingBar.setVisibility(View.GONE);
                    binding.tvStoresError.setVisibility(View.GONE);

                    if (state.getStores() == null || state.getStores().isEmpty()) {
                        binding.tvStoresHeader.setText(R.string.result_stores_empty);
                        binding.tvStoresHeader.setVisibility(View.VISIBLE);
                        binding.rvStores.setVisibility(View.GONE);
                    } else {
                        binding.tvStoresHeader.setText(category != null
                                ? getString(R.string.result_stores_heading, category)
                                : getString(R.string.result_stores_heading_fallback));
                        binding.tvStoresHeader.setVisibility(View.VISIBLE);
                        binding.rvStores.setVisibility(View.VISIBLE);
                        storeAdapter.submitList(state.getStores());
                    }
                    updateMapMarkers(state.getStores() != null ? state.getStores() : java.util.Collections.emptyList());
                    break;

                case ERROR:
                    binding.btnFindStores.setEnabled(true);
                    binding.storesLoadingBar.setVisibility(View.GONE);
                    binding.tvStoresHeader.setVisibility(View.GONE);
                    binding.rvStores.setVisibility(View.GONE);
                    binding.tvStoresError.setVisibility(View.VISIBLE);
                    binding.tvStoresError.setText(state.getErrorMessage());
                    break;
            }
        });
    }

    private void observeProductsState() {
        viewModel.getProductsState().observe(this, state -> {
            if (state.isLoading) {
                binding.tvProductsHeader.setVisibility(View.GONE);
                binding.rvProducts.setVisibility(View.GONE);
            } else if (state.errorMessage != null) {
                binding.tvProductsHeader.setVisibility(View.GONE);
                binding.rvProducts.setVisibility(View.GONE);
            } else if (!state.products.isEmpty()) {
                binding.tvProductsHeader.setVisibility(View.VISIBLE);
                binding.rvProducts.setVisibility(View.VISIBLE);
                productAdapter.submitList(state.products);
            }
        });
    }

    // ── Location logic ────────────────────────────────────────────────────────

    private void requestLocationAndSearch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fetchLocationAndSearch();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    @SuppressLint("MissingPermission")
    private void fetchLocationAndSearch() {
        viewModel.getStoresState().getValue(); // ensure observer is active
        // Show loading while we wait for location
        binding.storesLoadingBar.setVisibility(View.VISIBLE);
        binding.btnFindStores.setEnabled(false);

        fusedLocationClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        this.userLocation = new GeoPoint(location.getLatitude(), location.getLongitude());
                        if (mapView != null) {
                            binding.cardMap.setVisibility(View.VISIBLE);
                            mapView.getController().animateTo(userLocation);
                        }
                        
                        viewModel.findNearbyStoresAndProducts(
                                location.getLatitude(),
                                location.getLongitude(),
                                category != null ? category : "clothing",
                                color != null ? color : "",
                                gender != null ? gender : "unisex",
                                style != null ? style : "casual"
                        );
                    } else {
                        // Location unavailable (e.g. GPS off on emulator)
                        Snackbar.make(binding.getRoot(),
                                "Could not get location. Enable GPS and try again.",
                                Snackbar.LENGTH_LONG).show();
                        binding.storesLoadingBar.setVisibility(View.GONE);
                        binding.btnFindStores.setEnabled(true);
                    }
                })
                .addOnFailureListener(e -> {
                    Snackbar.make(binding.getRoot(),
                            "Location error: " + e.getMessage(),
                            Snackbar.LENGTH_LONG).show();
                    binding.storesLoadingBar.setVisibility(View.GONE);
                    binding.btnFindStores.setEnabled(true);
                });
    }

    private void updateMapMarkers(java.util.List<com.emsi.clothing_prediction_app.domain.model.Store> stores) {
        if (mapView == null) return;
        
        // Clear previous markers (except location overlay)
        mapView.getOverlays().removeIf(overlay -> overlay instanceof Marker);
        binding.cardMap.setVisibility(View.VISIBLE);
        
        for (com.emsi.clothing_prediction_app.domain.model.Store store : stores) {
            GeoPoint pos = new GeoPoint(store.getLatitude(), store.getLongitude());
            Marker marker = new Marker(mapView);
            marker.setPosition(pos);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(store.getName());
            marker.setSnippet(store.getAddress());
            
            marker.setOnMarkerClickListener((m, mapView1) -> {
                m.showInfoWindow();
                fetchRoute(m.getPosition());
                
                // Set click listener on the info window view
                if (m.getInfoWindow() != null && m.getInfoWindow().getView() != null) {
                    m.getInfoWindow().getView().setOnClickListener(v -> {
                        String uri = String.format(java.util.Locale.US, "google.navigation:q=%f,%f", 
                                m.getPosition().getLatitude(), m.getPosition().getLongitude());
                        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                        mapIntent.setPackage("com.google.android.apps.maps");
                        try {
                            startActivity(mapIntent);
                        } catch (Exception e) {
                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(uri)));
                        }
                    });
                }
                return true;
            });
            
            mapView.getOverlays().add(marker);
        }
        
        mapView.invalidate();
    }

    private void fetchRoute(GeoPoint destination) {
        if (userLocation == null) {
            Snackbar.make(binding.getRoot(), "Waiting for your location...", Snackbar.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                String urlStr = String.format(java.util.Locale.US,
                        "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=geojson",
                        userLocation.getLongitude(), userLocation.getLatitude(),
                        destination.getLongitude(), destination.getLatitude());

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", getPackageName());

                int responseCode = conn.getResponseCode();
                if (responseCode != 200) {
                    throw new Exception("Server returned " + responseCode);
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                JSONArray routes = json.getJSONArray("routes");
                if (routes.length() > 0) {
                    JSONObject route = routes.getJSONObject(0);
                    JSONObject geometry = route.getJSONObject("geometry");
                    JSONArray coordinates = geometry.getJSONArray("coordinates");

                    java.util.List<GeoPoint> routePoints = new ArrayList<>();
                    for (int i = 0; i < coordinates.length(); i++) {
                        JSONArray coord = coordinates.getJSONArray(i);
                        routePoints.add(new GeoPoint(coord.getDouble(1), coord.getDouble(0)));
                    }

                    runOnUiThread(() -> drawRoute(routePoints));
                }
            } catch (Exception e) {
                runOnUiThread(() -> 
                    Snackbar.make(binding.getRoot(), "Could not calculate route: " + e.getMessage(), Snackbar.LENGTH_LONG).show());
            }
        }).start();
    }

    private void drawRoute(java.util.List<GeoPoint> routePoints) {
        if (currentRoute != null) {
            mapView.getOverlays().remove(currentRoute);
        }

        currentRoute = new Polyline();
        currentRoute.setPoints(routePoints);
        currentRoute.setColor(android.graphics.Color.BLUE);
        currentRoute.setWidth(8.0f);
        
        mapView.getOverlays().add(currentRoute);
        mapView.invalidate();
        
        // Zoom to show the whole route?
        // mapView.zoomToBoundingBox(currentRoute.getBounds(), true);
    }
}