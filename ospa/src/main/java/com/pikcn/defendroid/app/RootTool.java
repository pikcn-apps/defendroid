package com.pikcn.defendroid.app;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class RootTool {
    private static final String GOLDFISH = "goldfish";
    private static final String RANCHU = "ranchu";
    private static final String SDK = "sdk";

    private static final String GOOGLE_SDK = "google_sdk";

    private static final String[] FILES_TO_DETECT = {
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su",
            "/system/bin/.ext/su",
            "/system/usr/we-need-root/su",
            "/cache/su", "/data/su", "/dev/su"
    };

    private static final String[] ROOT_APPS = {
            "com.topjohnwu.magisk",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.noshufou.android.su",
            "me.phh.superuser"
    };

    public static boolean isRooted(PackageManager packageManager) {
        // No reliable way to determine if an android phone is rooted, since a rooted phone could
        // always disguise itself as non-rooted. Some common approaches can be found on SO:
        // https://stackoverflow.com/questions/1101380/determine-if-running-on-a-rooted-device
        if (isEmulator()) {
            System.out.println("ROOTED: Running in Emulator");
            return true;
        }
        System.out.println("Build.TAGS: " + Build.TAGS);
        if (Build.TAGS != null && Build.TAGS.contains("test-keys")) {
            // check user debug modes also.TEST KEYS
            // DEV KEYS, NON RELEASE KEYS, DANGEROUS PROPS
            System.out.println("ROOTED: Has Test Keys");
            return true;
        }

        for (String filePath : FILES_TO_DETECT) {
            File file = new File(filePath);
            if (file.exists()) {
                System.out.println("ROOTED: file exists - " + file.getAbsolutePath());
                return true;
            } else {
                System.out.println("file doesn't exist - " + file.getAbsolutePath());
            }
        }

        final String paths = System.getenv("PATH");
        if (paths != null) {
            for (String pathDir : paths.split(":")) {
                final File file = new File(pathDir, "su");
                if (file.exists()) {
                    System.out.println("ROOTED: binary exists - " + file.getAbsolutePath());
                    return true;
                } else {
                    System.out.println("binary doesn't exist - " + file.getAbsolutePath());
                }
            }
        }

        HashSet<String> installedApps = systemPackages(packageManager);
        installedApps.retainAll(Arrays.asList(ROOT_APPS));
        if (!installedApps.isEmpty()) {
            System.out.println("ROOTED: system apps - " + installedApps);
            return true;
        }

        return isSuBinPresent();
    }

    private static HashSet<String> systemPackages(PackageManager packageManager) {
        HashSet<String> resultSet = new HashSet<>();
        List<PackageInfo> packList = packageManager.getInstalledPackages(0);
        for (int i = 0; i < packList.size(); i++) {
            PackageInfo packInfo = packList.get(i);
            if ((packInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                resultSet.add(packInfo.packageName);
            }
        }
        return resultSet;
    }

    public static boolean isEmulator() {
        System.out.println("PRODUCT: " + Build.PRODUCT);
        System.out.println("HARDWARE: " + Build.HARDWARE);

        return Build.PRODUCT.contains(SDK) || Build.PRODUCT.contains(GOOGLE_SDK) ||
                Build.HARDWARE.contains(GOLDFISH) || Build.HARDWARE.contains(RANCHU);
    }

    public static boolean isSuBinPresent() {
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(new String[]{"which", "su"});

            try (final BufferedInputStream in = new BufferedInputStream(process.getInputStream());
                 final BufferedInputStream err = new BufferedInputStream(process.getErrorStream())) {
                int processResult = process.waitFor();
                final String stdout = readAllText(in, StandardCharsets.UTF_8);
                final String stderr = readAllText(err, StandardCharsets.UTF_8);
                System.out.println("process result: " + processResult);
                System.out.println("stdout: " + stdout);
                System.out.println("stderr: " + stderr);

                return stdout != null || (stderr != null && stderr.contains("permission denied"));
            }
        } catch (Exception t) {
            return false;
        } finally {
            if (process != null) process.destroy();
        }
    }

    public static String readAllText(final InputStream inputStream, final Charset charset) {
        byte[] data = readAllBytes(inputStream);
        if (data == null || data.length == 0) {
            return null;
        } else {
            return new String(data, charset);
        }
    }

    private static byte[] readAllBytes(final InputStream inputStream) {
        byte[] buffer = new byte[8 * 1024];
        try (final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            int temp;
            while ((temp = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, temp);
            }
            return byteArrayOutputStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}