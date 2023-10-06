package com.pikcn.defendroid.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.Observer;

import java.util.ArrayList;
import java.util.List;

public class ScanWorker implements Runnable {
    public static final List<AppsScanResult> APPS_SCAN_RESULTS = new ArrayList<>();
    public static final List<SettingsScanResult> SETTINGS_SCAN_RESULTS = new ArrayList<>();
    private Context context;
    private final Observer<Integer> observer;
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    public ScanWorker(@NonNull final Context context, @NonNull final Observer<Integer> observer) {
        this.context = context.getApplicationContext();
        this.observer = observer;
        HANDLER.post(() -> observer.onChanged(1));    // ENQUEUED

    }
    @Override
    public void run() {
        try {
            HANDLER.post(() -> observer.onChanged(2));  // RUNNING
            scanApps();
            scanSettings();
            HANDLER.post(() -> observer.onChanged(3));  // SUCCEEDED
        } catch (Exception e) {
            HANDLER.post(() -> observer.onChanged(4));  // FAILED
            e.printStackTrace();
        } finally {
            context = null;
        }
    }

    private synchronized void scanApps() {
        synchronized (APPS_SCAN_RESULTS) {
            APPS_SCAN_RESULTS.clear();
            APPS_SCAN_RESULTS.addAll(AppsScanner.appAnalysis(context.getApplicationContext()));
        }
    }

    private synchronized void scanSettings() {
        synchronized (SETTINGS_SCAN_RESULTS) {
            SETTINGS_SCAN_RESULTS.clear();
            SETTINGS_SCAN_RESULTS.addAll(SettingsScanner.systemAnalysis(context.getApplicationContext()));
        }
    }
}