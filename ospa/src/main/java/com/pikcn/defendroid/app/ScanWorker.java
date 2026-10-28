/*
 * Copyright (C) 2026 Pikcn Technologies (OPC) Private Limited
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.pikcn.defendroid.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import com.pikcn.defendroid.BuildConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.IntConsumer;

public final class ScanWorker implements Runnable {
    public static final int STATE_ENQUEUED = 1;
    public static final int STATE_RUNNING = 2;
    public static final int STATE_SUCCEEDED = 3;
    public static final int STATE_FAILED = 4;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());
    private static final Object RESULTS_LOCK = new Object();
    private static final AtomicLong LATEST_SCAN_GENERATION = new AtomicLong();
    private static final String SCAN_SYSTEM_APPS_KEY = "scan_system_apps";
    private static final String SKIP_DISABLED_APPS_KEY = "skip_disabled_apps";
    private static final List<AppsScanResult> APPS_SCAN_RESULTS = new ArrayList<>();
    private static final List<SettingsScanResult> SETTINGS_SCAN_RESULTS = new ArrayList<>();
    private static boolean completedScan;
    private final Context context;
    private final long generation;
    private final IntConsumer stateConsumer;

    public ScanWorker(@NonNull final Context context, @NonNull final IntConsumer stateConsumer) {
        this.context = context.getApplicationContext();
        synchronized (RESULTS_LOCK) {
            this.generation = LATEST_SCAN_GENERATION.incrementAndGet();
            APPS_SCAN_RESULTS.clear();
            SETTINGS_SCAN_RESULTS.clear();
            completedScan = false;
        }
        this.stateConsumer = stateConsumer;
    }

    @Override
    public void run() {
        try {
            postState(STATE_RUNNING);
            final SharedPreferences preferences =
                    PreferenceManager.getDefaultSharedPreferences(context);
            final boolean includeSystemApps = preferences.getBoolean(SCAN_SYSTEM_APPS_KEY, false);
            final boolean skipDisabledApps = preferences.getBoolean(SKIP_DISABLED_APPS_KEY, false);
            final List<AppsScanResult> appsResults = AppsScanner.appAnalysis(
                    context, includeSystemApps, skipDisabledApps);
            if (generation != LATEST_SCAN_GENERATION.get()) {
                postState(STATE_FAILED);
                return;
            }
            final List<SettingsScanResult> settingsResults = SettingsScanner.systemAnalysis(context);
            synchronized (RESULTS_LOCK) {
                if (generation != LATEST_SCAN_GENERATION.get()) {
                    postState(STATE_FAILED);
                    return;
                }
                APPS_SCAN_RESULTS.clear();
                APPS_SCAN_RESULTS.addAll(appsResults);
                SETTINGS_SCAN_RESULTS.clear();
                SETTINGS_SCAN_RESULTS.addAll(settingsResults);
                completedScan = true;
            }
            postState(STATE_SUCCEEDED);
        } catch (RuntimeException e) {
            postState(STATE_FAILED);
            if (BuildConfig.DEBUG) {
                Log.d(ScanWorker.class.getCanonicalName(),
                        "Unexpected error in ScanWorker thread", e);
            }
        }
    }

    private void postState(final int state) {
        HANDLER.post(() -> stateConsumer.accept(
                state == STATE_SUCCEEDED && generation != LATEST_SCAN_GENERATION.get()
                        ? STATE_FAILED
                        : state));
    }

    @NonNull
    public static List<AppsScanResult> getAppsScanResults() {
        synchronized (RESULTS_LOCK) {
            return new ArrayList<>(APPS_SCAN_RESULTS);
        }
    }

    @NonNull
    public static List<SettingsScanResult> getSettingsScanResults() {
        synchronized (RESULTS_LOCK) {
            return new ArrayList<>(SETTINGS_SCAN_RESULTS);
        }
    }

    public static boolean hasCompletedScan() {
        synchronized (RESULTS_LOCK) {
            return completedScan;
        }
    }
}
