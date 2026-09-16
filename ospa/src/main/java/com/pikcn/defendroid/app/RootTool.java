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

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class RootTool {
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

    private RootTool() { throw new UnsupportedOperationException(); }

    static boolean isRooted(PackageManager packageManager) {
        // No reliable way to determine if an android phone is rooted, since a rooted phone could
        // always disguise itself as non-rooted. Some common approaches can be found on SO:
        // https://stackoverflow.com/questions/1101380/determine-if-running-on-a-rooted-device
        if (isEmulator()) {
            return true;
        }
        if (Build.TAGS != null && Build.TAGS.contains("test-keys")) {
            // check user debug modes also.TEST KEYS
            // DEV KEYS, NON RELEASE KEYS, DANGEROUS PROPS
            return true;
        }

        for (String filePath : FILES_TO_DETECT) {
            File file = new File(filePath);
            if (file.exists()) {
                return true;
            }
        }

        final String paths = System.getenv("PATH");
        if (paths != null) {
            for (String pathDir : paths.split(":")) {
                final File file = new File(pathDir, "su");
                if (file.exists()) {
                    return true;
                }
            }
        }

        final Set<String> installedApps = installedPackages(packageManager);
        installedApps.retainAll(Arrays.asList(ROOT_APPS));
        return !installedApps.isEmpty();
    }

    private static Set<String> installedPackages(final PackageManager packageManager) {
        final Set<String> resultSet = new HashSet<>();
        final List<PackageInfo> packList = packageManager.getInstalledPackages(0);
        for (final PackageInfo packInfo : packList) {
            resultSet.add(packInfo.packageName);
        }
        return resultSet;
    }

    private static boolean isEmulator() {
        return Build.PRODUCT.contains(SDK)
                || Build.PRODUCT.contains(GOOGLE_SDK)
                || Build.HARDWARE.contains(GOLDFISH)
                || Build.HARDWARE.contains(RANCHU);
    }

}
