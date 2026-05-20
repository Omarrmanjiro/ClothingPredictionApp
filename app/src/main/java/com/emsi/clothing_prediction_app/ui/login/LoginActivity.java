package com.emsi.clothing_prediction_app.ui.login;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.emsi.clothing_prediction_app.R;
import com.emsi.clothing_prediction_app.databinding.ActivityLoginBinding;
import com.emsi.clothing_prediction_app.ui.main.MainActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;

    private final ActivityResultLauncher<Intent> googleSignInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        firebaseAuthWithGoogle(account.getIdToken());
                    } catch (ApiException e) {
                        Log.w(TAG, "Google sign in failed", e);
                        showError();
                    }
                } else {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnGoogleSignIn.setEnabled(true);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        // Skip login if already signed in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            goToMainActivity();
            return;
        }

        // Configure Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // The button is now a custom LinearLayout — wire its click normally
        binding.btnGoogleSignIn.setOnClickListener(v -> {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnGoogleSignIn.setEnabled(false);
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            googleSignInLauncher.launch(signInIntent);
        });

        setupAvatarVideo();
    }

    private void setupAvatarVideo() {
        Uri videoUri = Uri.parse(
                "android.resource://" + getPackageName() + "/" + R.raw.my_avatar
        );
        binding.videoAvatar.setVideoURI(videoUri);

        binding.videoAvatar.setOnPreparedListener(mp -> {
            mp.setLooping(true);
            // Sound is ON — avatar video plays with audio
            binding.videoAvatar.start();
        });

        // Safety fallback loop
        binding.videoAvatar.setOnCompletionListener(mp -> binding.videoAvatar.start());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding != null && !binding.videoAvatar.isPlaying()) {
            binding.videoAvatar.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (binding != null && binding.videoAvatar.isPlaying()) {
            binding.videoAvatar.pause();
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        goToMainActivity();
                    } else {
                        Log.w(TAG, "Firebase auth failed", task.getException());
                        showError();
                    }
                });
    }

    private void goToMainActivity() {
        // finish() destroys this activity — video stops automatically
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void showError() {
        binding.progressBar.setVisibility(View.GONE);
        binding.btnGoogleSignIn.setEnabled(true);
        Toast.makeText(this, R.string.login_error, Toast.LENGTH_LONG).show();
    }
}
