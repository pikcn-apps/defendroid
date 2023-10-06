package com.pikcn.defendroid.app;


import android.app.KeyguardManager;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageManager;
import android.icu.text.SimpleDateFormat;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.Settings;

import java.io.BufferedInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Locale;

public class DroidHelper {

    public static final int FLAGS = PackageManager.GET_ACTIVITIES |
            PackageManager.GET_CONFIGURATIONS |
            PackageManager.GET_GIDS |
            PackageManager.GET_INSTRUMENTATION |
            PackageManager.GET_INTENT_FILTERS |
            PackageManager.GET_META_DATA |
            PackageManager.GET_PERMISSIONS |
            PackageManager.GET_PROVIDERS |
            PackageManager.GET_RECEIVERS |
            PackageManager.GET_SERVICES |
            PackageManager.GET_SHARED_LIBRARY_FILES |
            PackageManager.GET_SIGNING_CERTIFICATES |
            PackageManager.GET_URI_PERMISSION_PATTERNS;

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.1 (L1) Ensure device firmware is up to date
     * Ensure that the device is kept up to date with security patch levels
     * Firmware updates often include critical security fixes that reduce the probability of an attacker remotely exploiting the device. The device should be on the latest security patch level as applicable
     *
     * @param context Application Context
     * @return true if the security patch date is not older than 2 months
     */
    public static boolean isSecurityPatched(final Context context) {
        try {
            long twoMonths = 1000L * 60L * 60L * 24L * 60L;
            long patchDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(android.os.Build.VERSION.SECURITY_PATCH).getTime();

            long now = System.currentTimeMillis();

            System.out.println("Patch date: " + android.os.Build.VERSION.SECURITY_PATCH +
                    " is " + (now - patchDate) / (1000L * 60L * 60L * 24L) + " days old");
            return now - patchDate < twoMonths;


        } catch (ParseException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.2 (L1) Ensure 'Screen Lock' is set to 'Enabled'
     * Enabling Screen Lock requires user authentication before interacting with the device. As a result, Screen Lock strengthens application and data protection and improves device security
     *
     * @param context Application Context
     * @return true if PIN, pattern or password is set on the device
     */
    public static boolean isDeviceSecured(final Context context) {
        final KeyguardManager keyguardManager = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
        return keyguardManager.isDeviceSecure();
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.3 (L1) Ensure 'Make pattern visible' is set to 'Disabled' (if using a pattern as device lock mechanism)
     * Keeping device unlock patterns visible during device unlock can reveal the pattern and is vulnerable to shoulder surfing attacks. Therefore, is it not a best practice to make the device pattern visible.
     *
     * @param context Application Context
     * @return true if using a pattern as device lock mechanism and pattern is visible
     */
    public static boolean isPatternVisible(final Context context) {
        try {
            int visible = Settings.Secure.getInt(context.getContentResolver(), "lock_pattern_visible_pattern", -1);
            System.out.println("lock_pattern_visible_pattern = " + visible);
            return visible == 1;
        } catch (final SecurityException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.4 (L1) Ensure 'Make pattern visible' is set to 'Disabled' (if using a pattern as device lock mechanism)
     * Keeping device unlock patterns visible during device unlock can reveal the pattern and is vulnerable to shoulder surfing attacks. Therefore, is it not a best practice to make the device pattern visible.
     *
     * @param context Application Context
     * @return true if using a pattern as device lock mechanism and pattern is visible
     */
    public static boolean isLockScreenTimeoutZero(final Context context) {
        try {
            final int timeout = Settings.Secure.getInt(context.getContentResolver(), "lock_screen_lock_after_timeout", -1);
            System.out.println("lock_screen_lock_after_timeout = " + timeout);
            return timeout == 0;
        } catch (final SecurityException e) {
            e.printStackTrace();
            return true;
        }
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.5 (L1) Ensure 'Power button instantly locks' is set to 'Enabled'
     *
     * @param context Application Context
     * @return
     */
    public static boolean isInstantPowerLockSet(final Context context) {
        try {
            final int result = Settings.Secure.getInt(context.getContentResolver(), "power_button_instantly_locks", -1);
            System.out.println("power_button_instantly_locks = " + result);
            return result == 1;
        } catch (final SecurityException e) {
            e.printStackTrace();
            return true;
        }
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.6 (L1) Ensure 'Lock Screen Message' is configured
     *
     * @param context Application Context
     * @return
     */
    public static boolean isLockScreenMessageSet(Context context) {
        return false;
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.7 (L2) Do not connect to untrusted Wi-Fi networks
     *
     * @param context Application Context
     * @return
     */
    public static boolean isWiFiSecure(Context context) {
        WifiManager wifi = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo wi = wifi.getConnectionInfo();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            int type = wi.getCurrentSecurityType();
            return type != WifiInfo.SECURITY_TYPE_OPEN;
        } else {
            // TODO: for SDK 30 how to check WiFi status?
            return true;
        }
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.8 (L2) Ensure 'Show passwords' is set to 'Disabled'
     *
     * @param context Application Context
     * @return
     */
    public static boolean isPasswordHidden(Context context) {
        int show = Settings.System.getInt(context.getContentResolver(),
                Settings.System.TEXT_SHOW_PASSWORD, 0);
        return show == 0;
    }

    /**
     * CIS_Google_Android_Benchmark_v1.4.0
     * 1.9 (L1) Ensure 'Developer Options' is set to 'Disabled'
     *
     * @param context Application Context
     * @return true if Developer Options are enabled
     */
    public static boolean isDeveloperModeEnabled(Context context) {
        int dev = Settings.Global.getInt(context.getContentResolver(),
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0);
        return dev != 0;
    }

    /**
     * Continuation of CIS Android Benchmark 1.9
     *
     * @param context Application Context
     * @return true if ADB is enabled
     */
    public static boolean isAdbEnabled(Context context) {
        int adb = Settings.Global.getInt(context.getContentResolver(),
                Settings.Global.ADB_ENABLED, 0);
        return adb != 0;
    }

    /**
     * 1.10 (L1) Ensure 'Install unknown apps' is set to 'Disabled'
     *
     * @param context Application Context
     * @return true if any app is allowed to install unknown apps
     */
    public static boolean isUnknownSourcesDisabled(Context context) {
        return false;
    }

    /**
     * 1.11 (L1) Do not root a user device
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isDeviceRooted(Context context) {
        return false;
    }

    /**
     * 1.12 (L2) Ensure 'Smart Lock' is set to 'Disabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isSmartLockEnabled(Context context) {
        return false;
    }

    /**
     * 1.13 (L2) Ensure 'Lock SIM card' is set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isSimLockEnabled(Context context) {
        return false;
    }

    /**
     * 1.14 (L2) Ensure 'Find My Device' is set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isFindMyDeviceEnabled(Context context) {
        return false;
    }

    /**
     * 1.15 (L1) Ensure 'Use network-provided time' and 'Use networkprovided time zone' are set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isNetWorkProvidedTimeEnabled(Context context) {
        return false;
    }

    /**
     * 1.16 (L1) Ensure 'Remotely locate this device' is set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isLocationTrackingEnabled(Context context) {
        return false;
    }

    /**
     * 1.17 (L1) Ensure 'Allow remote lock and erase' is set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isRemoteWipeEnabled(Context context) {
        return false;
    }

    /**
     * 1.18 (L1) Ensure 'Scan device for security threats' is set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isAppScanningEnabled(Context context) {
        return false;
    }

    /**
     * 1.19 (L1) Ensure 'Improve harmful app detection' is set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isNewAppSubmissionEnabled(Context context) {
        return false;
    }

    /**
     * 1.20 (L1) Ensure 'Ask for unlock pattern/PIN/password before unpinning' is set to 'Enabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isUnpinningSecure(Context context) {
        return false;
    }

    /**
     * 1.21 (L1) Ensure 'Screen timeout' is set to '1 minute or less'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isScreenTimeoutShort(Context context) {
        return false;
    }

    /**
     * 1.22 (L1) Ensure 'Wi-Fi assistant' is set to 'Disabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isWifiAssistantDisabled(Context context) {
        return false;
    }

    /**
     * 1.23 (L1) Keep device Apps up to date
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isAutoAppUpdateEnabled(Context context) {
        return false;
    }

    /**
     * 1.24 (L1) Ensure 'Add users from lock screen' is set to 'Disabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isAddUsersDisabled(Context context) {
        return false;
    }

    /**
     * 1.25 (L1) Ensure 'Guest profiles' do not exist
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isGuestProfilesDisabled(Context context) {
        return false;
    }

    // 1.26 (L1) Review app permissions periodically

    /**
     * 1.27 (L1) Ensure 'Instant apps' is set to 'Disabled'
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isInstantAppsDisabled(Context context) {
        return false;
    }

    /**
     * 1.28 (L1) Ensure 'Bluetooth' Pairing is Configured
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isBluetoothEnabled(Context context) {
        int bt = Settings.Global.getInt(context.getContentResolver(),
                Settings.Global.BLUETOOTH_ON, 0);
        return bt != 0 || isBluetoothEnabled();
    }

    /**
     * 1.29 (L1) Ensure that no 3rd party keyboards are installed
     *
     * @param context Application Context
     * @return true if device is rooted
     */
    public static boolean isKeyboardAppInstalled(Context context) {
        return false;
    }

    // 1.30 (L1) Review existing user profiles periodically

    public static boolean isLockAutomaticallySet(Context applicationContext) {
        return false;
    }

    public static boolean isBluetoothEnabled() {
        try {
            BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
            return btAdapter != null && btAdapter.isEnabled();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean isHotspotEnabled(Context context) {
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        try {

            Method method = wifiManager.getClass().getDeclaredMethod("isWifiApEnabled");
            method.setAccessible(true);
            Boolean booleanValue = (Boolean) method.invoke(wifiManager, (Object[]) null);
            if (Boolean.TRUE.equals(booleanValue)) {
                return true;
            }
        } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException |
                 NoSuchMethodException e) {
            e.printStackTrace();
            return isHotspotEnabled2(wifiManager);
        }
        return false;
    }

    public static boolean isHotspotEnabled2(WifiManager wifiManager) {
        try {
            Method method = wifiManager.getClass().getDeclaredMethod("getWifiApState");
            method.setAccessible(true);
            Integer actualState = (Integer) method.invoke(wifiManager, (Object[]) null);
            if (Integer.valueOf(13).equals(actualState)) {
                return true;
            }
        } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException |
                 NoSuchMethodException e) {
            e.printStackTrace();
        }
        return false;
    }


    public static boolean isSeLinuxPolicyEnabled() {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec("getenforce");

            try (final BufferedInputStream in = new BufferedInputStream(process.getInputStream());
                 final BufferedInputStream err = new BufferedInputStream(process.getErrorStream())) {
                int processResult = process.waitFor();
                final String stdout = RootTool.readAllText(in, StandardCharsets.UTF_8);
                final String stderr = RootTool.readAllText(err, StandardCharsets.UTF_8);
                System.out.println("process result: " + processResult);
                System.out.println("stdout: " + stdout);
                System.out.println("stderr: " + stderr);
                return "Enforcing".equals(stdout);
            }
        } catch (Exception t) {
            return false;
        } finally {
            if (process != null) process.destroy();
        }
    }


    public static boolean isVerifiedSource(final PackageManager pm, final String packageName) {
        try {
            final InstallSourceInfo installer = pm.getInstallSourceInfo(packageName);
            /*&& installer.getUpdateOwnerPackageName().equals("com.android.vending")*/
            /*&& installer.getUpdateOwnerPackageName().equals("com.android.vending")*/
            return "com.android.vending".equals(installer.getInitiatingPackageName()) && "com.android.vending".equals(installer.getInstallingPackageName()) && "com.android.vending".equals(installer.getOriginatingPackageName());
        } catch (PackageManager.NameNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getOsName(int sdk) {
        switch (sdk) {
            case 1:
                return String.format(Locale.US, "Android 1.0 | Base (SDK %d)", sdk);
            case 2:
                return String.format(Locale.US, "Android 1.1 | Petit Four (SDK %d)", sdk);
            case 3:
                return String.format(Locale.US, "Android 1.5 | Cupcake (SDK %d)", sdk);
            case 4:
                return String.format(Locale.US, "Android 1.6 |  Donut (SDK %d)", sdk);
            case 5:
                return String.format(Locale.US, "Android 2.0 |  Eclair (SDK %d)", sdk);
            case 6:
                return String.format(Locale.US, "Android 2.0.1 |  Eclair (SDK %d)", sdk);
            case 7:
                return String.format(Locale.US, "Android 2.1 | Eclair (SDK %d)", sdk);
            case 8:
                return String.format(Locale.US, "Android 2.2 | Froyo (SDK %d)", sdk);
            case 9:
                return String.format(Locale.US, "Android 2.3.0 – 2.3.2 | Gingerbread (SDK %d)", sdk);
            case 10:
                return String.format(Locale.US, "Android 2.3.3 – 2.3.7 | Gingerbread (SDK %d)", sdk);
            case 11:
                return String.format(Locale.US, "Android 3.0 | Honeycomb (SDK %d)", sdk);
            case 12:
                return String.format(Locale.US, "Android 3.1 | Honeycomb (SDK %d)", sdk);
            case 13:
                return String.format(Locale.US, "Android 3.2 | Honeycomb (SDK %d)", sdk);
            case 14:
                return String.format(Locale.US, "Android 4.0.1 – 4.0.2 | Ice Cream Sandwich (SDK %d)", sdk);
            case 15:
                return String.format(Locale.US, "Android 4.0.3 – 4.0.4 | Ice Cream Sandwich (SDK %d)", sdk);
            case 16:
                return String.format(Locale.US, "Android 4.1 | Jelly Bean (SDK %d)", sdk);
            case 17:
                return String.format(Locale.US, "Android 4.2 | Jelly Bean (SDK %d)", sdk);
            case 18:
                return String.format(Locale.US, "Android 4.3 | Jelly Bean (SDK %d)", sdk);
            case 19:
                return String.format(Locale.US, "Android 4.4 | KitKat (SDK %d)", sdk);
            case 20:
                return String.format(Locale.US, "Android 4.4W | KitKat (SDK %d)", sdk);
            case 21:
                return String.format(Locale.US, "Android 5.0 | Lollipop (SDK %d)", sdk);
            case 22:
                return String.format(Locale.US, "Android 5.1 | Lollipop (SDK %d)", sdk);
            case 23:
                return String.format(Locale.US, "Android 6 | Marshmallow (SDK %d)", sdk);
            case 24:
                return String.format(Locale.US, "Android 7.0 | Nougat (SDK %d)", sdk);
            case 25:
                return String.format(Locale.US, "Android 7.1 | Nougat (SDK %d)", sdk);
            case 26:
                return String.format(Locale.US, "Android 8.0 | Oreo (SDK %d)", sdk);
            case 27:
                return String.format(Locale.US, "Android 8.1 | Oreo (SDK %d)", sdk);
            case 28:
                return String.format(Locale.US, "Android 9 | Pie (SDK %d)", sdk);
            case 29:
                return String.format(Locale.US, "Android 10 | Android Q (SDK %d)", sdk);
            case 30:
                return String.format(Locale.US, "Android 11 | Android R (SDK %d)", sdk);
            case 31:
                return String.format(Locale.US, "Android 12 | Android S (SDK %d)", sdk);
            case 32:
                return String.format(Locale.US, "Android 12L | Android S (SDK %d)", sdk);
            case 33:
                return String.format(Locale.US, "Android 13 | Tiramisu (SDK %d)", sdk);
            case 34:
                return String.format(Locale.US, "Android 14 | Upside Down Cake (SDK %d)", sdk);
            default:
                return String.format(Locale.US, "Android <Unknown> (SDK %d)", sdk);
        }
    }


}