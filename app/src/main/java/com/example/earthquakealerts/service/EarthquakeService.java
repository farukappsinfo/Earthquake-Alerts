package com.example.earthquakealerts.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.example.earthquakealerts.MainActivity;
import com.example.earthquakealerts.R;
import com.example.earthquakealerts.api.EarthquakeApiService;
import com.example.earthquakealerts.model.EarthquakeResponse;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EarthquakeService extends Service {

    private static final String CHANNEL_ID = "EarthquakeForegroundService";
    private static final String PREFS_NAME = "EarthquakePrefs";
    private static final String NOTIFIED_IDS_KEY = "notified_ids";
    private Handler handler = new Handler();
    private Runnable runnable;
    private EarthquakeApiService apiService;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        setupRetrofit();
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://earthquake.usgs.gov/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(EarthquakeApiService.class);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Earthquake Monitor Active")
                .setContentText("Monitoring for real-time alerts...")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } else {
            startForeground(1, notification);
        }

        startMonitoring();
        return START_STICKY;
    }

    private void startMonitoring() {
        runnable = new Runnable() {
            @Override
            public void run() {
                checkForUpdates();
                handler.postDelayed(this, 60000); // প্রতি ১ মিনিটে চেক করবে
            }
        };
        handler.post(runnable);
    }

    private void checkForUpdates() {
        apiService.getRecentEarthquakes().enqueue(new Callback<EarthquakeResponse>() {
            @Override
            public void onResponse(Call<EarthquakeResponse> call, Response<EarthquakeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<EarthquakeResponse.Feature> features = response.body().getFeatures();
                    if (features == null || features.isEmpty()) return;

                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    Set<String> notifiedIds = prefs.getStringSet(NOTIFIED_IDS_KEY, new HashSet<>());
                    Set<String> newNotifiedIds = new HashSet<>(notifiedIds);

                    // চেক করা হচ্ছে লেটেস্ট ১০টি ভূমিকম্পের মধ্যে কোনটি নতুন
                    for (int i = 0; i < Math.min(features.size(), 10); i++) {
                        EarthquakeResponse.Feature feature = features.get(i);
                        String quakeId = feature.getProperties().getTitle();
                        double mag = feature.getProperties().getMag();

                        // শুধুমাত্র ৩.০ এর বেশি শক্তিশালী ভূমিকম্পের নোটিফিকেশন দেবে
                        if (!notifiedIds.contains(quakeId) && mag >= 3.0) {
                            sendAlertNotification(feature.getProperties().getTitle(), "Magnitude: " + mag);
                            newNotifiedIds.add(quakeId);
                        }
                    }
                    
                    // লিমিট রাখা হচ্ছে যাতে লিস্ট খুব বড় না হয়
                    if (newNotifiedIds.size() > 50) {
                        newNotifiedIds.clear();
                    }
                    prefs.edit().putStringSet(NOTIFIED_IDS_KEY, newNotifiedIds).apply();
                }
            }

            @Override
            public void onFailure(Call<EarthquakeResponse> call, Throwable t) {}
        });
    }

    private void sendAlertNotification(String title, String message) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String alertChannelId = "earthquake_realtime_alerts";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(alertChannelId, "Real-time Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 1000, 500, 1000});
            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, alertChannelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("⚠️ NEW EARTHQUAKE DETECTED!")
                .setContentText(title + "\n" + message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(Notification.DEFAULT_ALL)
                .setAutoCancel(true);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID, "Earthquake Monitoring Service", NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(runnable);
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
