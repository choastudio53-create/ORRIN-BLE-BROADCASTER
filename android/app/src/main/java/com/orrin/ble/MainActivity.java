package com.orrin.ble;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final int BLE_PERMISSION_REQUEST = 1001;
    private static final int SCAN_DURATION_SECONDS = 10;

    private TextView status;
    private TextView results;
    private Button scanButton;

    private BleDiscoveryManager discoveryManager;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        discoveryManager = new BleDiscoveryManager(this);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setPadding(32, 40, 32, 32);
        layout.setBackgroundColor(Color.rgb(18, 18, 18));

        TextView title = new TextView(this);
        title.setText("ORRIN BLE BROADCASTER");
        title.setTextColor(Color.rgb(0, 230, 118));
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setTextColor(Color.WHITE);
        status.setTextSize(15);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 24, 0, 24);

        scanButton = new Button(this);
        scanButton.setText("START BLE SCAN (10 SEC)");
        scanButton.setOnClickListener(v -> startBleScan());

        results = new TextView(this);
        results.setTextColor(Color.WHITE);
        results.setTextSize(13);
        results.setPadding(0, 24, 0, 0);
        results.setText("Discovered Devices:\nNone");

        layout.addView(title);
        layout.addView(status);
        layout.addView(scanButton);
        layout.addView(results);

        setContentView(layout);

        requestBlePermissions();
    }

    private void requestBlePermissions() {

        List<String> permissions = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            permissions.add(Manifest.permission.BLUETOOTH_SCAN);
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT);
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE);

        } else {

            permissions.add(
                Manifest.permission.ACCESS_FINE_LOCATION
            );
        }

        List<String> missingPermissions = new ArrayList<>();

        for (String permission : permissions) {

            if (checkSelfPermission(permission)
                    != PackageManager.PERMISSION_GRANTED) {

                missingPermissions.add(permission);
            }
        }

        if (missingPermissions.isEmpty()) {
            inspectBleCapabilities();
        } else {
            requestPermissions(
                missingPermissions.toArray(new String[0]),
                BLE_PERMISSION_REQUEST
            );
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

        if (requestCode == BLE_PERMISSION_REQUEST) {

            boolean allGranted = grantResults.length > 0;

            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                inspectBleCapabilities();
            } else {
                status.setText("BLE Permissions Denied");
                scanButton.setEnabled(false);
            }
        }
    }

    private void inspectBleCapabilities() {

        try {

            Map<String, Object> capabilities =
                BleCapabilityDetector.inspect(this);

            String report =
                "Android Native Bridge\n\n" +
                "Application: Initialized\n" +
                "Bridge: Connected\n\n" +
                "BLE Hardware: " +
                capabilities.get("bluetooth_le_supported") + "\n" +
                "Adapter Available: " +
                capabilities.get("adapter_available") + "\n" +
                "Bluetooth Enabled: " +
                capabilities.get("bluetooth_enabled") + "\n" +
                "BLE Advertising: " +
                capabilities.get("advertising_supported") + "\n\n" +
                "Scan Permission: " +
                capabilities.get("scan_permission") + "\n" +
                "Connect Permission: " +
                capabilities.get("connect_permission") + "\n" +
                "Advertise Permission: " +
                capabilities.get("advertise_permission") + "\n" +
                "Permissions Granted: " +
                capabilities.get("runtime_permissions_granted");

            status.setText(report);

        } catch (Exception e) {

            status.setText(
                "BLE Inspection Failed: " +
                e.getClass().getSimpleName()
            );
        }
    }

    private void startBleScan() {

        scanButton.setEnabled(false);
        results.setText("Scanning nearby BLE devices...");

        boolean started = discoveryManager.startScan(
            SCAN_DURATION_SECONDS
        );

        if (!started) {
            status.setText(
                "BLE Scan could not start.\n" +
                "Check Bluetooth and permissions."
            );
            results.setText("No scan results.");
            scanButton.setEnabled(true);
            return;
        }

        status.setText("BLE Discovery: Scanning (10 seconds)");

        handler.postDelayed(() -> {

            Map<String, Map<String, Object>> devices =
                discoveryManager.getDiscoveredDevices();

            StringBuilder report = new StringBuilder();
            report.append("Discovered Devices: ")
                .append(devices.size())
                .append("\n\n");

            if (devices.isEmpty()) {
                report.append("No BLE devices discovered.");
            } else {

                int index = 1;

                for (Map<String, Object> device : devices.values()) {

                    report.append("Device ")
                        .append(index++)
                        .append("\n");

                    report.append("Name: ")
                        .append(device.get("name"))
                        .append("\n");

                    report.append("Address: ")
                        .append(device.get("address"))
                        .append("\n");

                    report.append("RSSI: ")
                        .append(device.get("rssi"))
                        .append(" dBm\n");

                    report.append("Connectable: ")
                        .append(device.get("connectable"))
                        .append("\n\n");
                }
            }

            results.setText(report.toString());
            status.setText("BLE Discovery: Completed");
            scanButton.setEnabled(true);

        }, (SCAN_DURATION_SECONDS * 1000L) + 500L);
    }

    @Override
    protected void onDestroy() {

        if (discoveryManager != null) {
            discoveryManager.stopScan();
        }

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
