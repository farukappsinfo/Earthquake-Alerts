package com.example.earthquakealerts;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.earthquakealerts.api.EarthquakeApiService;
import com.example.earthquakealerts.databinding.ActivityMainBinding;
import com.example.earthquakealerts.model.EarthquakeResponse;
import com.example.earthquakealerts.service.EarthquakeService;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private EarthquakeApiService apiService;
    private InterstitialAd mInterstitialAd;
    private Handler scrollHandler = new Handler(Looper.getMainLooper());
    private Runnable scrollRunnable;
    private int scrollX = 0;
    private int scrollDirection = 1;

    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean allGranted = true;
                for (Boolean isGranted : result.values()) {
                    if (!isGranted) {
                        allGranted = false;
                        break;
                    }
                }
                if (allGranted) {
                    startEarthquakeService();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Ads
        MobileAds.initialize(this, initializationStatus -> {
            loadTestInterstitialAd();
        });

        // Load Banner Ad
        AdRequest adRequest = new AdRequest.Builder().build();
        binding.adView.loadAd(adRequest);

        // Enable Scrolling Text
        if (binding.tvScrollingAlert != null) {
            binding.tvScrollingAlert.setSelected(true);
        }

        setupRetrofit();
        checkPermissions();
        setupClickListeners();
        startAutoScrollGuidelines();
        
        binding.btnHistory.setOnClickListener(v -> {
            showInterstitialAndNavigate();
        });

        fetchLatestAlert();
    }

    private void loadTestInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, "ca-app-pub-3940256099942544/1033173712", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        mInterstitialAd = null;
                    }
                });
    }

    private void showInterstitialAndNavigate() {
        if (mInterstitialAd != null) {
            mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    startActivity(new Intent(MainActivity.this, HistoryActivity.class));
                    loadTestInterstitialAd();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull com.google.android.gms.ads.AdError adError) {
                    startActivity(new Intent(MainActivity.this, HistoryActivity.class));
                }
            });
            mInterstitialAd.show(this);
        } else {
            startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            loadTestInterstitialAd();
        }
    }

    private void setupClickListeners() {
        // Guideline Click Listeners
        if (binding.cardDropCover != null) {
            binding.cardDropCover.setOnClickListener(v -> showGuidelineDialog("Drop & Cover", "Drop to your hands and knees. Take cover under a sturdy table or desk. Stay indoors until the shaking stops."));
        }
        if (binding.cardStayOutside != null) {
            binding.cardStayOutside.setOnClickListener(v -> showGuidelineDialog("Stay Outside", "Move away from buildings, streetlights, and utility wires. Stay in the open until shaking stops."));
        }
        if (binding.cardGetNews != null) {
            binding.cardGetNews.setOnClickListener(v -> showGuidelineDialog("Get News", "Follow official instructions on the radio or TV. Use social media for verified news only."));
        }
        if (binding.cardNoElevators != null) {
            binding.cardNoElevators.setOnClickListener(v -> showGuidelineDialog("No Elevators", "Do not use elevators. They may lose power. If you are inside one, get out as soon as possible."));
        }
        if (binding.cardStopDriving != null) {
            binding.cardStopDriving.setOnClickListener(v -> showGuidelineDialog("Stop Driving", "Pull over safely to a clear location. Avoid stopping near buildings or underpasses. Stay in your vehicle."));
        }
        if (binding.cardAftermath != null) {
            binding.cardAftermath.setOnClickListener(v -> showGuidelineDialog("First Aid", "Check yourself and others for injuries. If anyone is injured, seek emergency medical help immediately."));
        }
        if (binding.cardGasLeaks != null) {
            binding.cardGasLeaks.setOnClickListener(v -> showGuidelineDialog("Gas Leaks", "If you smell gas or hear hissing, open a window and leave the building immediately. Turn off the main gas valve."));
        }

        // Privacy Policy
        if (binding.btnPrivacyPolicy != null) {
            binding.btnPrivacyPolicy.setOnClickListener(v -> showPrivacyPolicy());
        }

        // WhatsApp Click
        if (binding.layoutWhatsApp != null) {
            binding.layoutWhatsApp.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=8801302060434"))));
        }

        // Email Click
        if (binding.layoutEmail != null) {
            binding.layoutEmail.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:faruk.appsinfo@gamil.com"));
                startActivity(Intent.createChooser(intent, "Send Email"));
            });
        }
    }

    private void showGuidelineDialog(String title, String message) {
        new MaterialAlertDialogBuilder(this).setTitle(title).setMessage(message).setPositiveButton("Got it", null).show();
    }

    private void showPrivacyPolicy() {
        String policy = "Privacy Policy for QuakeTrack\n\n" +
                "1. Data Collection: We do not collect, store, or share any personal user data. We prioritize your privacy.\n\n" +
                "2. Network Usage: The app uses your internet connection to fetch real-time earthquake data from official USGS sources.\n\n" +
                "3. Background Monitoring: This app runs a foreground service to provide you with critical earthquake alerts even when the app is closed.\n\n" +
                "4. Advertising: We use Google AdMob to show ads. AdMob may collect anonymous device data for better ad relevance.\n\n" +
                "By using this app, you agree to these terms.";

        new MaterialAlertDialogBuilder(this).setTitle("Privacy Policy & Terms").setMessage(policy).setPositiveButton("Accept", null).show();
    }

    private void startAutoScrollGuidelines() {
        scrollRunnable = new Runnable() {
            @Override
            public void run() {
                if (binding.tipsScrollView != null) {
                    int maxScroll = binding.tipsScrollView.getChildAt(0).getWidth() - binding.tipsScrollView.getWidth();
                    if (scrollDirection == 1) {
                        scrollX += 200;
                        if (scrollX >= maxScroll) { scrollX = maxScroll; scrollDirection = -1; }
                    } else {
                        scrollX -= 200;
                        if (scrollX <= 0) { scrollX = 0; scrollDirection = 1; }
                    }
                    binding.tipsScrollView.smoothScrollTo(scrollX, 0);
                }
                scrollHandler.postDelayed(this, 5000);
            }
        };
        scrollHandler.postDelayed(scrollRunnable, 5000);
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                startEarthquakeService();
            } else { requestPermissionLauncher.launch(new String[]{Manifest.permission.POST_NOTIFICATIONS}); }
        } else { startEarthquakeService(); }
    }

    private void startEarthquakeService() {
        Intent serviceIntent = new Intent(this, EarthquakeService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(serviceIntent);
        else startService(serviceIntent);
    }

    private void setupRetrofit() {
        apiService = new Retrofit.Builder().baseUrl("https://earthquake.usgs.gov/").addConverterFactory(GsonConverterFactory.create()).build().create(EarthquakeApiService.class);
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            NetworkCapabilities cp = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return cp != null && (cp.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || cp.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
        }
        return false;
    }

    private void fetchLatestAlert() {
        if (!isNetworkAvailable()) return;
        apiService.getRecentEarthquakes().enqueue(new Callback<EarthquakeResponse>() {
            @Override
            public void onResponse(Call<EarthquakeResponse> call, Response<EarthquakeResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().getFeatures().isEmpty()) {
                    updateUI(response.body().getFeatures().get(0));
                }
            }
            @Override public void onFailure(Call<EarthquakeResponse> call, Throwable t) {}
        });
    }

    private void updateUI(EarthquakeResponse.Feature feature) {
        EarthquakeResponse.Properties props = feature.getProperties();
        binding.tvLatestMagnitude.setText(String.format(Locale.getDefault(), "%.1f mag", props.getMag()));
        binding.tvLatestPlace.setText(props.getPlace());
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        binding.tvLatestTime.setText("Occurred at: " + sdf.format(new Date(props.getTime())));

        binding.latestAlertCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MapsActivity.class);
            intent.putExtra("lat", feature.getGeometry().getCoordinates().get(1));
            intent.putExtra("lng", feature.getGeometry().getCoordinates().get(0));
            intent.putExtra("title", props.getTitle());
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        scrollHandler.removeCallbacks(scrollRunnable);
    }
}
