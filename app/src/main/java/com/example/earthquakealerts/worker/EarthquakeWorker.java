package com.example.earthquakealerts.worker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.earthquakealerts.MainActivity;
import com.example.earthquakealerts.R;
import com.example.earthquakealerts.api.EarthquakeApiService;
import com.example.earthquakealerts.model.EarthquakeResponse;
import java.io.IOException;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class EarthquakeWorker extends Worker {

    private static final String PREFS_NAME = "EarthquakePrefs";
    private static final String LAST_ID_KEY = "last_id";

    public EarthquakeWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://earthquake.usgs.gov/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        EarthquakeApiService apiService = retrofit.create(EarthquakeApiService.class);

        try {
            Response<EarthquakeResponse> response = apiService.getRecentEarthquakes().execute();
            if (response.isSuccessful() && response.body() != null && !response.body().getFeatures().isEmpty()) {
                EarthquakeResponse.Feature latest = response.body().getFeatures().get(0);
                String latestId = latest.getProperties().getTitle(); // Using title as a simple unique ID

                SharedPreferences prefs = getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                String lastId = prefs.getString(LAST_ID_KEY, "");

                if (!latestId.equals(lastId)) {
                    // New earthquake detected!
                    sendNotification(latest.getProperties().getTitle(), "Magnitude: " + latest.getProperties().getMag());
                    prefs.edit().putString(LAST_ID_KEY, latestId).apply();
                }
            }
        } catch (IOException e) {
            return Result.retry();
        }

        return Result.success();
    }

    private void sendNotification(String title, String message) {
        NotificationManager notificationManager = (NotificationManager) getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "earthquake_alerts";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Earthquake Alerts", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplicationContext(), channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("NEW EARTHQUAKE ALERT!")
                .setContentText(title + "\n" + message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(1, builder.build());
    }
}
