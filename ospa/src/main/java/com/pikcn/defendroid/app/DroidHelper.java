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

import android.app.KeyguardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.icu.text.SimpleDateFormat;
import android.net.wifi.WifiManager;
import android.os.UserManager;
import android.provider.Settings;
import android.util.Log;

import com.pikcn.defendroid.BuildConfig;

import java.text.ParseException;
import java.util.Date;
import java.util.Locale;

final class DroidHelper {
    private static final long MAXIMUM_SCREEN_TIMEOUT_MILLIS = 120_000L;

    static final int FLAGS = PackageManager.GET_META_DATA |
            PackageManager.GET_PERMISSIONS |
            PackageManager.GET_RECEIVERS |
            PackageManager.GET_SERVICES;

    private DroidHelper() {
        throw new UnsupportedOperationException();
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.1: keep device firmware up to date.
     *
     * @return true when the security patch date is less than 60 days old
     */
    static boolean isSecurityPatched() {
        try {
            final long sixtyDays = 1000L * 60L * 60L * 24L * 60L;
            final Date parsedPatchDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .parse(android.os.Build.VERSION.SECURITY_PATCH);
            if (parsedPatchDate == null) {
                return false;
            }
            final long patchDate = parsedPatchDate.getTime();
            return System.currentTimeMillis() - patchDate < sixtyDays;
        } catch (ParseException e) {
            if (BuildConfig.DEBUG) {
                Log.d(DroidHelper.class.getCanonicalName(),
                        "Cannot parse " + android.os.Build.VERSION.SECURITY_PATCH, e);
            }
            return false;
        }
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.2: enable a secure screen lock.
     */
    static boolean isDeviceSecured(final Context context) {
        final KeyguardManager keyguardManager =
                (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
        return keyguardManager != null && keyguardManager.isDeviceSecure();
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.3: hide the unlock pattern.
     */
    static boolean isPatternVisible(final Context context) {
        try {
            final int visible = Settings.Secure.getInt(
                    context.getContentResolver(), "lock_pattern_visible_pattern", -1);
            return visible == 1;
        } catch (SecurityException e) {
            if (BuildConfig.DEBUG) {
                Log.d(DroidHelper.class.getCanonicalName(),
                        "Cannot get Settings.Secure lock_pattern_visible_pattern", e);
            }
            return false;
        }
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.4: lock immediately after timeout.
     */
    static boolean isLockScreenTimeoutZero(final Context context) {
        try {
            final int timeout = Settings.Secure.getInt(
                    context.getContentResolver(), "lock_screen_lock_after_timeout");
            return timeout == 0;
        } catch (Settings.SettingNotFoundException | SecurityException e) {
            if (BuildConfig.DEBUG) {
                Log.d(DroidHelper.class.getCanonicalName(),
                        "Cannot get Settings.Secure lock_screen_lock_after_timeout", e);
            }
            return true;
        }
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.5: power button instantly locks.
     */
    static boolean isInstantPowerLockSet(final Context context) {
        try {
            final int result = Settings.Secure.getInt(
                    context.getContentResolver(), "power_button_instantly_locks");
            return result == 1;
        } catch (Settings.SettingNotFoundException | SecurityException e) {
            if (BuildConfig.DEBUG) {
                Log.d(DroidHelper.class.getCanonicalName(),
                        "Cannot get Settings.Secure power_button_instantly_locks", e);
            }
            return true;
        }
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.8: hide passwords while typing.
     */
    static boolean isPasswordHidden(final Context context) {
        final int show = Settings.System.getInt(
                context.getContentResolver(), Settings.System.TEXT_SHOW_PASSWORD, 0);
        return show == 0;
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.9: disable developer options.
     */
    static boolean isDeveloperModeEnabled(final Context context) {
        final int enabled = Settings.Global.getInt(
                context.getContentResolver(), Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0);
        return enabled != 0;
    }

    static boolean isAdbEnabled(final Context context) {
        final int enabled = Settings.Global.getInt(
                context.getContentResolver(), Settings.Global.ADB_ENABLED, 0);
        return enabled != 0;
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.14: use automatic time and time zone.
     *
     * <p>The public settings can be absent or ignored on some devices, so this reports only an
     * explicit disabled value and treats an unavailable value as unknown.</p>
     */
    static boolean isAutomaticTimeOrTimeZoneDisabled(final Context context) {
        final int automaticTime = Settings.Global.getInt(
                context.getContentResolver(), Settings.Global.AUTO_TIME, -1);
        final int automaticTimeZone = Settings.Global.getInt(
                context.getContentResolver(), Settings.Global.AUTO_TIME_ZONE, -1);
        return automaticTime == 0 || automaticTimeZone == 0;
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.20: use a screen timeout of two minutes or less.
     */
    static boolean isScreenTimeoutLongerThanTwoMinutes(final Context context) {
        final long timeout = Settings.System.getLong(
                context.getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, -1L);
        return timeout > MAXIMUM_SCREEN_TIMEOUT_MILLIS;
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.26: disable Bluetooth when it is not required.
     */
    static boolean isBluetoothEnabled(final Context context) {
        final int enabled = Settings.Global.getInt(
                context.getContentResolver(), Settings.Global.BLUETOOTH_ON, 0);
        return enabled == 1;
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 1.28: periodically review existing user profiles.
     *
     * <p>This public API sees only profiles associated with the current user. It intentionally
     * does not request privileged user-management access.</p>
     */
    static boolean hasAssociatedProfilesToReview(final Context context) {
        final UserManager userManager = context.getSystemService(UserManager.class);
        return userManager != null && userManager.getUserProfiles().size() > 1;
    }

    /**
     * CIS Google Android Benchmark v1.6.0, 2.10: disable Wi-Fi scanning when Wi-Fi is off.
     */
    @SuppressWarnings("deprecation")
    static boolean isWifiScanningAlwaysAvailable(final Context context) {
        final WifiManager wifiManager = context.getSystemService(WifiManager.class);
        return wifiManager != null && wifiManager.isScanAlwaysAvailable();
    }

    static String getOsName(final int sdk) {
        return switch (sdk) {
            case 1, 2, 3 -> "Android Cupcake";
            case 4 -> "Android Donut";
            case 5, 6, 7 -> "Android Eclair";
            case 8 -> "Android Froyo";
            case 9, 10 -> "Android Gingerbread";
            case 11, 12, 13 -> "Android Honeycomb";
            case 14, 15 -> "Android Ice Cream Sandwich";
            case 16, 17, 18, 19, 20 -> "Android KitKat";
            case 21, 22 -> "Android 5 (Lollipop)";
            case 23 -> "Android 6 (Marshmallow)";
            case 24, 25 -> "Android 7 (Nougat)";
            case 26, 27 -> "Android 8 (Oreo)";
            case 28 -> "Android 9 (Pie)";
            case 29 -> "Android 10 (Q)";
            case 30 -> "Android 11 (R)";
            case 31, 32 -> "Android 12 (S)";
            case 33 -> "Android 13 (Tiramisu)";
            case 34 -> "Android 14 (Upside Down Cake)";
            case 35 -> "Android 15 (Vanilla Ice Cream)";
            case 36 -> "Android 16 (Baklava)";
            case 37 -> "Android 17 (Cinnamon Bun)";
            case 38 -> "Android 18";
            default -> "an unknown Android version";
        };
    }
}
