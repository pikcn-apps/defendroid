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

package com.pikcn.defendroid;

import android.os.Build;
import android.os.StrictMode;

import androidx.annotation.DoNotInline;
import androidx.annotation.RequiresApi;

import com.pikcn.defendroid.ui.MainActivity;

/** Installs comprehensive, local-only diagnostics for development builds. */
public final class DefendroidDebugApplication extends DefendroidApplication {
    @Override
    public void onCreate() {
        final StrictMode.ThreadPolicy.Builder threadPolicy =
                new StrictMode.ThreadPolicy.Builder(StrictMode.getThreadPolicy())
                .detectAll()
                .detectCustomSlowCalls()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .detectResourceMismatches()
                .detectUnbufferedIo()
                .penaltyLog();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Api34.enableExplicitGcDetection(threadPolicy);
        }
        StrictMode.setThreadPolicy(threadPolicy.build());

        final StrictMode.VmPolicy.Builder vmPolicy =
                new StrictMode.VmPolicy.Builder(StrictMode.getVmPolicy())
                .detectAll()
                .detectActivityLeaks()
                .detectCleartextNetwork()
                .detectContentUriWithoutPermission()
                .detectCredentialProtectedWhileLocked()
                .detectFileUriExposure()
                .detectImplicitDirectBoot()
                .detectLeakedClosableObjects()
                .detectLeakedRegistrationObjects()
                .detectLeakedSqlLiteObjects()
                .detectNonSdkApiUsage()
                .detectUntaggedSockets()
                // Allow one active instance plus one legitimate recreation/launch overlap.
                .setClassInstanceLimit(MainActivity.class, 2)
                .penaltyLog();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Api31.enableContextAndIntentDetection(vmPolicy);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            Api36.enableBlockedBackgroundLaunchDetection(vmPolicy);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            Api37.enableImplicitUriPermissionGrantDetection(vmPolicy);
        }
        StrictMode.setVmPolicy(vmPolicy.build());

        // Install diagnostics before application initialization so startup work is covered too.
        super.onCreate();
    }

    @RequiresApi(31)
    private static final class Api31 {
        private Api31() {
        }

        @DoNotInline
        static void enableContextAndIntentDetection(
                final StrictMode.VmPolicy.Builder vmPolicy) {
            vmPolicy.detectIncorrectContextUse()
                    .detectUnsafeIntentLaunch();
        }
    }

    @RequiresApi(34)
    private static final class Api34 {
        private Api34() {
        }

        @DoNotInline
        static void enableExplicitGcDetection(
                final StrictMode.ThreadPolicy.Builder threadPolicy) {
            threadPolicy.detectExplicitGc();
        }
    }

    @RequiresApi(36)
    private static final class Api36 {
        private Api36() {
        }

        @DoNotInline
        static void enableBlockedBackgroundLaunchDetection(
                final StrictMode.VmPolicy.Builder vmPolicy) {
            vmPolicy.detectBlockedBackgroundActivityLaunch();
        }
    }

    @RequiresApi(37)
    private static final class Api37 {
        private Api37() {
        }

        @DoNotInline
        static void enableImplicitUriPermissionGrantDetection(
                final StrictMode.VmPolicy.Builder vmPolicy) {
            vmPolicy.detectImplicitUriPermissionGrant();
        }
    }
}
