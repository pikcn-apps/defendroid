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
                    "Outdated Security patch",
                    "Review system updates to determine whether a newer security patch is available"));
        }

        if (!DroidHelper.isDeviceSecured(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.2 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "No Password set",
                    "Password must be set to protect your device"));
        }

        if (DroidHelper.isPatternVisible(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.3 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Lock pattern is visible",
                    "Lock Pattern must be hidden"));
        }

        if (!DroidHelper.isLockScreenTimeoutZero(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.4 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Lock Immediately is not set",
                    "Screen should lock immediately"));
        }

        if (!DroidHelper.isInstantPowerLockSet(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.5 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Instant power lock is not set",
                    "Power button should instantly lock the device"));
        }

        if (!DroidHelper.isPasswordHidden(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.8 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCK_AND_CREDENTIALS,
                    "Password characters are visible by default",
                    "Password characters should be hidden by default"));
        }

        if (DroidHelper.isDeveloperModeEnabled(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.9 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DEVELOPER_ACCESS,
                    "Developer Options are Enabled",
                    "Developer options must be disabled unless you use this device "
                            + "for Android app development or testing"));
        }

        if (DroidHelper.isAdbEnabled(applicationContext)) {
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DEVELOPER_ACCESS,
                    "ADB is Enabled",
                    "ADB must be disabled unless you use this device for Android app development or testing"));
        }

        if (RootTool.isRooted(context.getPackageManager())) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.11 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DEVICE_INTEGRITY,
                    "Possible root indicators detected",
                    "Review the device for rooting; an ordinary app cannot prove root status"));
        }

        if (DroidHelper.isAutomaticTimeOrTimeZoneDisabled(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.14 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.DATE_AND_TIME,
                    "Automatic time or time zone is disabled",
                    "Enable both network-provided time and network-provided time zone"));
        }

        if (DroidHelper.isScreenTimeoutLongerThanTwoMinutes(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.20 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.SCREEN_TIMEOUT,
                    "Screen timeout is long",
                    "Use a screen timeout of 2 minutes or less"));
        }

        if (DroidHelper.isBluetoothEnabled(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.26 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.BLUETOOTH,
                    "Bluetooth is enabled",
                    "Turn Bluetooth off when it is not needed or review all paired devices"));
        }

        if (DroidHelper.hasAssociatedProfilesToReview(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 1.28 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.USER_PROFILES,
                    "Associated user profiles require review",
                    "Review associated profiles and remove any that are no longer required"));
        }

        if (DroidHelper.isWifiScanningAlwaysAvailable(applicationContext)) {
            // CIS_Google_Android_Benchmark_v1.6.0 - 2.10 //
            result.add(new SettingsScanResult(
                    SettingsScanResult.Category.LOCATION_SCANNING,
                    "Wi-Fi scanning is enabled",
                    "Disable Wi-Fi scanning when Wi-Fi is off to reduce location exposure"));
        }

        return result;
    }
}
