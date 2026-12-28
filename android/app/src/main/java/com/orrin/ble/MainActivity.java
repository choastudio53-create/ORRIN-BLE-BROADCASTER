
package com.orrin.ble;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final int BLE_PERMISSION_REQUEST = 1001;

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);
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

        layout.addView(title);
        layout.addView(status);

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
                status.setText(
                    "Android Native Bridge\n\n" +
                    "Permission Status: Denied\n\n" +
                    "BLE capability inspection requires " +
                    "the requested permissions."
                );
            }
        }
    }

    private void inspectBleCapabilities() {

        try {

            Map<String, Object> capabilities =
                BleCapabilityDetector.inspect(this);

            String report =
                "\nAndroid Native Bridge\n\n" +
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
                capabilities.get("advertise_permission") + "\n\n" +
                "Permissions Granted: " +
                capabilities.get("runtime_permissions_granted");

            status.setText(report);

        } catch (SecurityException e) {

            status.setText(
                "BLE Inspection Failed\n\n" +
                "Security Exception: Permission unavailable"
            );

        } catch (Exception e) {

            status.setText(
                "BLE Inspection Failed\n\n" +
                "Error: " + e.getClass().getSimpleName()
            );
        }
    }
}
