
package com.gpsconnect;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;

public class MainActivity extends Activity {

    private LinearLayout root;
    private TextView status;
    private final int padding = 24;

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, 8, 0, 8);
        return t;
    }

    private Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        return b;
    }

    private void setupScreen(String subtitle) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padding, padding, padding, padding);
        root.setBackgroundColor(Color.rgb(7, 17, 31));

        TextView brand = makeText(
            "GPS CONNECT", 22, Color.rgb(101, 230, 194)
        );
        brand.setGravity(Gravity.CENTER_VERTICAL);

        root.addView(brand);
        root.addView(makeText(subtitle, 14, Color.LTGRAY));

        setContentView(root);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(7, 17, 31));
        getWindow().setNavigationBarColor(Color.rgb(7, 17, 31));

        showHome();
    }

    private void showHome() {
        setupScreen("Private live location");

        root.addView(makeText(
            "Know where your device is.",
            27, Color.WHITE
        ));

        root.addView(makeText(
            "Choose how you want to use GPS Connect.",
            15, Color.LTGRAY
        ));

        Button locator = makeButton(
            "GPS LOCATOR - This phone sends location"
        );

        Button viewer = makeButton(
            "GPS VIEWER - View another phone"
        );

        root.addView(locator);
        root.addView(viewer);

        root.addView(makeText(
            "This starter build can acquire GPS fixes. " +
            "Remote pairing and the live viewer map are not implemented yet.",
            13, Color.YELLOW
        ));

        locator.setOnClickListener(v -> showLocator());
        viewer.setOnClickListener(v -> showViewer());
    }

    private void showLocator() {
        setupScreen("GPS LOCATOR - Sender phone");

        status = makeText(
            "GPS sharing is OFF", 18, Color.WHITE
        );
        root.addView(status);

        root.addView(makeText(
            "Start tracking to grant location permission " +
            "and keep GPS active with a visible notification.",
            14, Color.LTGRAY
        ));

        Button start = makeButton("START GPS SHARING");
        Button stop = makeButton("STOP GPS SHARING");
        Button back = makeButton("BACK");

        root.addView(start);
        root.addView(stop);
        root.addView(back);

        start.setOnClickListener(v -> requestAndStart());

        stop.setOnClickListener(v -> {
            stopService(new Intent(this, LocationService.class));
            status.setText("GPS sharing is OFF");
        });

        back.setOnClickListener(v -> showHome());
    }

    private void requestAndStart() {
        if (Build.VERSION.SDK_INT >= 23 &&
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[] {
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                },
                11
            );

        } else {
            startTracking();
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode,
        String[] permissions,
        int[] grantResults
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        );

        if (requestCode == 11 &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            startTracking();

        } else if (status != null) {
            status.setText("Location permission denied.");
        }
    }

    private void startTracking() {
        Intent intent = new Intent(this, LocationService.class);

        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }

        status.setText(
            "GPS service started. Check the notification."
        );
    }

    private void showViewer() {
        setupScreen("GPS VIEWER - Receiver phone");

        root.addView(makeText(
            "Viewer mode", 24, Color.WHITE
        ));

        root.addView(makeText(
            "Remote pairing and the live map are not active " +
            "in this starter build.",
            15, Color.LTGRAY
        ));

        Button back = makeButton("BACK");
        root.addView(back);

        back.setOnClickListener(v -> showHome());
    }
}

