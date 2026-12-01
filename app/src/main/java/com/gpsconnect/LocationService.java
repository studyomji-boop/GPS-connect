

package com.gpsconnect;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.*;

public class LocationService extends Service {

    private FusedLocationProviderClient client;
    private LocationCallback callback;

    private static final int NOTIFICATION_ID = 7;
    private static final String CHANNEL_ID = "gps_tracking";

    @Override
    public void onCreate() {
        super.onCreate();

        createChannel();

        Notification notification =
            new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("GPS Connect is tracking")
                .setContentText("Location service is active on this device")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setOngoing(true)
                .build();

        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            );
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }

        client = LocationServices.getFusedLocationProviderClient(this);

        LocationRequest request =
            new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 5000
            )
            .setMinUpdateIntervalMillis(3000)
            .build();

        callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                Location location = result.getLastLocation();

                if (location != null) {
                    getSharedPreferences("gps", MODE_PRIVATE)
                        .edit()
                        .putString(
                            "last_fix",
                            location.getLatitude() + "," +
                            location.getLongitude()
                        )
                        .putLong(
                            "last_fix_time",
                            System.currentTimeMillis()
                        )
                        .apply();
                }
            }
        };

        try {
            client.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper()
            );
        } catch (SecurityException ignored) {
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel =
                new NotificationChannel(
                    CHANNEL_ID,
                    "GPS tracking",
                    NotificationManager.IMPORTANCE_LOW
                );

            getSystemService(NotificationManager.class)
                .createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (client != null && callback != null) {
            client.removeLocationUpdates(callback);
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
