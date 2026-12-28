package com.orrin.ble;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BleDiscoveryManager {

    private final Context context;
    private final Handler handler;

    private BluetoothLeScanner scanner;
    private ScanCallback scanCallback;

    private final Map<String, Map<String, Object>> discoveredDevices =
        new LinkedHashMap<>();

    private boolean scanning = false;
    private Runnable scanTimeout;

    public BleDiscoveryManager(Context context) {
        this.context = context.getApplicationContext();
        this.handler = new Handler(Looper.getMainLooper());
    }

    public synchronized boolean startScan(int durationSeconds) {

        if (durationSeconds < 1 || durationSeconds > 60) {
            throw new IllegalArgumentException(
                "Scan duration must be between 1 and 60 seconds"
            );
        }

        if (scanning || !hasRequiredPermissions()) {
            return false;
        }

        BluetoothManager manager =
            (BluetoothManager) context.getSystemService(
                Context.BLUETOOTH_SERVICE
            );

        BluetoothAdapter adapter =
            manager != null ? manager.getAdapter() : null;

        if (adapter == null || !adapter.isEnabled()) {
            return false;
        }

        scanner = adapter.getBluetoothLeScanner();

        if (scanner == null) {
            return false;
        }

        discoveredDevices.clear();

        scanCallback = new ScanCallback() {

            @Override
            public void onScanResult(
                int callbackType,
                ScanResult result
            ) {
                recordDevice(result);
            }

            @Override
            public void onBatchScanResults(
                java.util.List<ScanResult> results
            ) {
                for (ScanResult result : results) {
                    recordDevice(result);
                }
            }

            @Override
            public void onScanFailed(int errorCode) {
                stopScan();
            }
        };

        ScanSettings settings = new ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_POWER)
            .build();

        try {
            scanner.startScan(null, settings, scanCallback);
            scanning = true;

            scanTimeout = this::stopScan;

            handler.postDelayed(
                scanTimeout,
                durationSeconds * 1000L
            );

            return true;

        } catch (SecurityException | IllegalStateException e) {
            scanning = false;
            scanCallback = null;
            return false;
        }
    }

    private synchronized void recordDevice(ScanResult result) {

        if (result == null) {
            return;
        }

        try {
            String address = result.getDevice().getAddress();

            Map<String, Object> device = new LinkedHashMap<>();

            device.put("address", address);
            device.put("name", result.getDevice().getName());
            device.put("rssi", result.getRssi());
            device.put("connectable",
                Build.VERSION.SDK_INT >= 26
                    ? result.isConnectable()
                    : null
            );

            discoveredDevices.put(address, device);

        } catch (SecurityException ignored) {
            // Device information is unavailable without permission.
        }
    }

    public synchronized void stopScan() {

        if (scanTimeout != null) {
            handler.removeCallbacks(scanTimeout);
            scanTimeout = null;
        }

        if (scanner != null && scanCallback != null) {
            try {
                scanner.stopScan(scanCallback);
            } catch (SecurityException | IllegalStateException ignored) {
                // Scanner may already be stopped.
            }
        }

        scanning = false;
        scanCallback = null;
    }

    public synchronized Map<String, Map<String, Object>>
    getDiscoveredDevices() {

        return new LinkedHashMap<>(discoveredDevices);
    }

    public synchronized boolean isScanning() {
        return scanning;
    }

    private boolean hasRequiredPermissions() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            boolean scanGranted =
                context.checkSelfPermission(
                    Manifest.permission.BLUETOOTH_SCAN
                ) == PackageManager.PERMISSION_GRANTED;

            boolean connectGranted =
                context.checkSelfPermission(
                    Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED;

            return scanGranted && connectGranted;
        }

        return context.checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }
}
