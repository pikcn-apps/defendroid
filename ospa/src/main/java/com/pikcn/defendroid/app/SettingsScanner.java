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

import java.util.ArrayList;
import java.util.List;

final class SettingsScanner {
    private SettingsScanner() { throw new UnsupportedOperationException(); }

    static List<SettingsScanResult> systemAnalysis(final Context context) {
        final List<SettingsScanResult> result = new ArrayList<>();
        final Context applicationContext = context.getApplicationContext();

        if (!DroidHelper.isSecurityPatched()) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.1 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.SYSTEM_UPDATE,
                    "Security patch is older than 60 days",
                    "Check for system updates to determine whether a newer security patch "
                            + "is available."));
        }

        if (!DroidHelper.isDeviceSecured(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.2 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "No secure screen lock is set",
                    "Set a PIN, pattern, or password to protect the device."));
        }

        if (DroidHelper.isPatternVisible(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.3 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Unlock pattern is visible",
                    "Disable the visible pattern option so that the unlock pattern is not "
                            + "displayed while it is entered."));
        }

        if (!DroidHelper.isLockScreenTimeoutZero(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.4 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Screen does not lock immediately",
                    "Set the automatic lock delay so that the device locks as soon as the "
                            + "screen turns off."));
        }

        if (!DroidHelper.isInstantPowerLockSet(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.5 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Power button does not lock instantly",
                    "Enable the option that locks the device immediately when the power "
                            + "button is pressed."));
        }

        if (!DroidHelper.isPasswordHidden(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.8 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Password characters are displayed while typing",
                    "Disable the option that shows password characters as they are entered."));
        }

        if (DroidHelper.isDeveloperModeEnabled(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.9 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DEVELOPER_ACCESS,
                    "Developer options are enabled",
                    "Disable developer options unless the device is used for Android app "
                            + "development or testing."));
        }

        if (DroidHelper.isAdbEnabled(applicationContext)) {
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DEVELOPER_ACCESS,
                    "USB debugging is enabled",
                    "Disable USB debugging unless the device is used for Android app "
                            + "development or testing."));
        }

        if (RootTool.isRooted(context.getPackageManager())) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.11 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DEVICE_INTEGRITY,
                    "Possible root indicators detected",
                    "Verify whether the device has been rooted. An app without privileged "
                            + "access cannot determine root status conclusively."));
        }

        if (DroidHelper.isAutomaticTimeOrTimeZoneDisabled(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.14 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DATE_AND_TIME,
                    "Automatic time or time zone is disabled",
                    "Enable network-provided time and network-provided time zone."));
        }

        if (DroidHelper.isScreenTimeoutLongerThanTwoMinutes(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.20 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.SCREEN_TIMEOUT,
                    "Screen timeout exceeds two minutes",
                    "Set the screen timeout to two minutes or less."));
        }

        if (DroidHelper.isBluetoothEnabled(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.26 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.BLUETOOTH,
                    "Bluetooth is enabled",
                    "Disable Bluetooth when it is not required, or review the list of paired "
                            + "devices."));
        }

        if (DroidHelper.hasAssociatedProfilesToReview(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.28 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.USER_PROFILES,
                    "Additional user profiles are present",
                    "Review the user profiles on this device and remove any that are no "
                            + "longer required."));
        }

        if (DroidHelper.isWifiScanningAlwaysAvailable(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 2.10 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCATION_SCANNING,
                    "Wi-Fi scanning is available while Wi-Fi is off",
                    "Disable Wi-Fi scanning in the location settings to reduce location "
                            + "exposure."));
        }

        return result;
    }
}
