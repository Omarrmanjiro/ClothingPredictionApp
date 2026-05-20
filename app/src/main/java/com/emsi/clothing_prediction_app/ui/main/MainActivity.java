package com.emsi.clothing_prediction_app.ui.main;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.emsi.clothing_prediction_app.R;
import com.emsi.clothing_prediction_app.data.remote.ApiClient;
import com.emsi.clothing_prediction_app.data.repository.PredictionRepository;
import com.emsi.clothing_prediction_app.databinding.ActivityMainBinding;
import com.emsi.clothing_prediction_app.domain.usecase.PredictImageUseCase;
import com.emsi.clothing_prediction_app.ui.login.LoginActivity;
import com.emsi.clothing_prediction_app.ui.result.ResultActivity;
import com.emsi.clothing_prediction_app.utils.ImageUtils;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

import java.io.File;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainViewModel viewModel;

    private Uri photoUri;
    private File selectedImageFile;

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Camera permission required.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), isSuccess -> {
                if (isSuccess && photoUri != null) {
                    processImageUri(photoUri);
                }
            });

    private final ActivityResultLauncher<Intent> pickGalleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    processImageUri(result.getData().getData());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        // Manual DI
        PredictionRepository repository = new PredictionRepository(ApiClient.getInstance());
        PredictImageUseCase useCase = new PredictImageUseCase(repository);
        viewModel = new ViewModelProvider(this, new MainViewModelFactory(useCase)).get(MainViewModel.class);

        setupListeners();
        observeViewModel();
    }

    private void setupListeners() {
        binding.btnGallery.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            pickGalleryLauncher.launch(intent);
        });

        binding.btnCamera.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            }
        });

        binding.btnAnalyze.setOnClickListener(v -> {
            if (selectedImageFile != null) {
                viewModel.analyzeImage(selectedImageFile);
            }
        });
    }

    private void observeViewModel() {
        viewModel.getUiState().observe(this, state -> {
            switch (state.getState()) {
                case IDLE:
                    binding.loadingOverlay.setVisibility(View.GONE);
                    break;
                case LOADING:
                    binding.loadingOverlay.setVisibility(View.VISIBLE);
                    binding.btnAnalyze.setEnabled(false);
                    break;
                case SUCCESS:
                    binding.loadingOverlay.setVisibility(View.GONE);
                    binding.btnAnalyze.setEnabled(true);

                    Intent intent = new Intent(MainActivity.this, ResultActivity.class);
                    intent.putExtra("PREDICTION", state.getPrediction().getPrediction());
                    intent.putExtra("CONFIDENCE", state.getPrediction().getConfidence());
                    intent.putExtra("CATEGORY", state.getPrediction().getCategory());
                    intent.putExtra("COLOR", state.getPrediction().getColor());
                    intent.putExtra("GENDER", state.getPrediction().getGender());
                    intent.putExtra("STYLE", state.getPrediction().getStyle());
                    intent.putExtra("SEASON", state.getPrediction().getSeason());
                    intent.putExtra("MATERIAL", state.getPrediction().getMaterial());
                    intent.putExtra("DESCRIPTION", state.getPrediction().getDescription());
                    if (state.getPrediction().getOccasions() != null) {
                        intent.putStringArrayListExtra("OCCASIONS",
                                new java.util.ArrayList<>(state.getPrediction().getOccasions()));
                    }
                    if (selectedImageFile != null) {
                        intent.putExtra("IMAGE_PATH", selectedImageFile.getAbsolutePath());
                    }
                    startActivity(intent);
                    viewModel.resetState();

                    // ── Reset the preview so the user starts fresh on the next scan ──
                    selectedImageFile = null;
                    binding.ivPreview.setImageDrawable(null);
                    binding.btnAnalyze.setEnabled(false);
                    break;
                case ERROR:
                    binding.loadingOverlay.setVisibility(View.GONE);
                    binding.btnAnalyze.setEnabled(true);
                    Snackbar.make(binding.getRoot(), state.getErrorMessage(), Snackbar.LENGTH_LONG).show();
                    viewModel.resetState();
                    break;
            }
        });
    }

    private void launchCamera() {
        File tempFile = new File(getCacheDir(), "capture_" + System.currentTimeMillis() + ".jpg");
        photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", tempFile);
        takePictureLauncher.launch(photoUri);
    }

    private void processImageUri(Uri uri) {
        try {
            selectedImageFile = ImageUtils.getCompressedImageFile(this, uri);
            binding.btnAnalyze.setEnabled(true);
            // Skip Glide's memory and disk cache — always read the fresh file from disk
            Glide.with(this)
                    .load(selectedImageFile)
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(binding.ivPreview);
        } catch (Exception e) {
            Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}