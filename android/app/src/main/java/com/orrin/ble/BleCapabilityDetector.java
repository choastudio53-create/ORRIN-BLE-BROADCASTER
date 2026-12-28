package com.orrin.ble;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeAdvertiser;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BleCapabilityDetector {

    private BleCapabilityDetector() {
    }

    public static Map<String, Object> inspect(Context context) {

        Map<String, Object> result = new LinkedHashMap<>();

        PackageManager pm = context.getPackageManager();

        boolean bleSupported = pm.hasSystemFeature(
            PackageManager.FEATURE_BLUETOOTH_LE
        );

        BluetoothManager manager =
            (BluetoothManager) context.getSystemService(
                Context.BLUETOOTH_SERVICE
            );

        BluetoothAdapter adapter =
            manager != null ? manager.getAdapter() : null;

        boolean adapterAvailable = adapter != null;

        boolean scanPermission;
        boolean connectPermission;
        boolean advertisePermission;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            scanPermission = hasPermission(
                context, Manifest.permission.BLUETOOTH_SCAN
            );

            connectPermission = hasPermission(
                context, Manifest.permission.BLUETOOTH_CONNECT
            );

            advertisePermission = hasPermission(
                context, Manifest.permission.BLUETOOTH_ADVERTISE
            );

        } else {

            scanPermission = hasPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            );

            connectPermission = true;
            advertisePermission = true;
        }

        boolean permissionsGranted =
            scanPermission &&
            connectPermission &&
            advertisePermission;

        Boolean bluetoothEnabled = null;
        Boolean advertisingSupported = null;

        if (adapterAvailable && connectPermission) {
            bluetoothEnabled = adapter.isEnabled();
        }

        if (adapterAvailable && advertisePermission) {

            BluetoothLeAdvertiser advertiser =
                adapter.getBluetoothLeAdvertiser();

            advertisingSupported = advertiser != null;
        }

        result.put("bluetooth_le_supported", bleSupported);
        result.put("adapter_available", adapterAvailable);
        result.put("bluetooth_enabled", bluetoothEnabled);
        result.put("advertising_supported", advertisingSupported);
        result.put("scan_permission", scanPermission);
        result.put("connect_permission", connectPermission);
        result.put("advertise_permission", advertisePermission);
        result.put("runtime_permissions_granted", permissionsGranted);
        result.put("verified", true);

        return result;
    }

    private static boolean hasPermission(
        Context context,
        String permission
    ) {
        return context.checkSelfPermission(permission)
            == PackageManager.PERMISSION_GRANTED;
    }
}
