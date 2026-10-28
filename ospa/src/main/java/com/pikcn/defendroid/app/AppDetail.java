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

import android.graphics.drawable.Drawable;
import android.os.Build;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

final class AppDetail {
    enum InstallSource { GOOGLE_PLAY, OTHER_INSTALLER, UNRECORDED, BUNDLED, UNKNOWN }

    String appName = "";
    String packageName = "";
    boolean isSystemApp;
    boolean isPreloaded;
    boolean isDisabled;
    boolean isSuspended;
    int targetSdkVersion;
    int compileSdkVersion;

    final Set<String> installer = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    InstallSource installSource = InstallSource.UNKNOWN;
    boolean hasInternetAccess;
    boolean usesClearTextTraffic;
    boolean usesAccessibilityService;
    boolean usesDeviceAdmin;
    private boolean isOld;
    boolean isUnlaunchable;
    boolean requestsInstallPackages;
    boolean isThirdPartyKeyboard;
    boolean inspectionFailed;
    final Set<String> grantedDangerousPermissionLabels =
            new TreeSet<>(String.CASE_INSENSITIVE_ORDER);


    void compute() {
        isOld = (targetSdkVersion > 0 && Build.VERSION.SDK_INT - targetSdkVersion > 2)
                || (compileSdkVersion > 0 && Build.VERSION.SDK_INT - compileSdkVersion > 2);
    }

    private boolean hasInstallSourceFinding() {
        return installSource == InstallSource.OTHER_INSTALLER
                || installSource == InstallSource.UNRECORDED;
    }

    private boolean isHiddenApp() {
        return isUnlaunchable && !isSystemApp;
    }


    boolean isUnsafe() {
        return !getAdvisoryCategories().isEmpty();
    }

    @NonNull
    @Override
    public String toString() {
        List<String> messages = getMessages();
        if (messages.isEmpty()) {
            return "No advisories.";
        } else {
            return String.join(System.lineSeparator(), messages);
        }
    }

    private List<String> getMessages() {
        List<String> messages = new ArrayList<>();
        if (inspectionFailed) {
            messages.add("The package could not be inspected completely.");
        }
        if (isOld) {
            final String deviceVersion = DroidHelper.getOsName(Build.VERSION.SDK_INT);
            if (compileSdkVersion > 0 && compileSdkVersion < targetSdkVersion) {
                messages.add("Compiled for " + DroidHelper.getOsName(compileSdkVersion)
                        + "; this device runs " + deviceVersion + ".");
            } else {
                messages.add("Targets " + DroidHelper.getOsName(targetSdkVersion)
                        + "; this device runs " + deviceVersion + ".");
            }
        }
        if (installSource == InstallSource.UNRECORDED) {
            messages.add("Installed from a source other than Google Play;"
                    + " no installer is recorded.");
        } else if (installSource == InstallSource.OTHER_INSTALLER) {
            messages.add("Installed from a source other than Google Play: "
                    + String.join(", ", installer) + ".");
        }

        if (hasInternetAccess) {
            messages.add("Can access the internet.");
        }

        if (usesClearTextTraffic) {
            messages.add("Its application manifest permits cleartext network traffic.");
        }

        if (usesAccessibilityService) {
            messages.add("Declares an accessibility service, which can observe and act on screen"
                    + " content.");
        }

        if (usesDeviceAdmin) {
            messages.add("Declares a legacy device administrator component; this mechanism is"
                    + " deprecated.");
        }

        if (isHiddenApp()) {
            messages.add("Not visible in the app launcher.");
        }

        if (requestsInstallPackages) {
            messages.add("Requests permission to install apps from unknown sources.");
        }

        if (!grantedDangerousPermissionLabels.isEmpty()) {
            messages.add("Granted sensitive permissions: "
                    + String.join("; ", grantedDangerousPermissionLabels) + ".");
        }

        if (isThirdPartyKeyboard) {
            messages.add("Provides a third-party keyboard; confirm that it is approved for use.");
        }

        if (isDisabled) {
            messages.add("The app is disabled.");
        }

        if (isSuspended) {
            messages.add("The app is suspended.");
        }

        return messages;
    }

    AppsScanResult toModel(Drawable icon) {
        final List<String> messages = getMessages();
        return new AppsScanResult(appName, packageName,
                String.join(System.lineSeparator(), messages), icon,
                getAdvisoryCategories(), isDisabled, isSuspended);
    }

    private Set<AppsScanResult.AdvisoryCategory> getAdvisoryCategories() {
        final Set<AppsScanResult.AdvisoryCategory> categories =
                EnumSet.noneOf(AppsScanResult.AdvisoryCategory.class);
        if (inspectionFailed) {
            categories.add(AppsScanResult.AdvisoryCategory.INSPECTION_ERROR);
        }
        if (usesAccessibilityService) {
            categories.add(AppsScanResult.AdvisoryCategory.ACCESSIBILITY);
        }
        if (usesDeviceAdmin) {
            categories.add(AppsScanResult.AdvisoryCategory.DEVICE_ADMIN);
        }
        if (requestsInstallPackages) {
            categories.add(AppsScanResult.AdvisoryCategory.APP_INSTALLATION);
        }
        if (isThirdPartyKeyboard) {
            categories.add(AppsScanResult.AdvisoryCategory.KEYBOARD);
        }
        if (!grantedDangerousPermissionLabels.isEmpty()) {
            categories.add(AppsScanResult.AdvisoryCategory.SENSITIVE_PERMISSIONS);
        }
        if (hasInternetAccess) {
            categories.add(AppsScanResult.AdvisoryCategory.NETWORK);
        }
        if (hasInstallSourceFinding()) {
            categories.add(AppsScanResult.AdvisoryCategory.INSTALL_SOURCE);
        }
        if (isOld) {
            categories.add(AppsScanResult.AdvisoryCategory.COMPATIBILITY);
        }
        if (isHiddenApp()) {
            categories.add(AppsScanResult.AdvisoryCategory.HIDDEN_APP);
        }
        return categories;
    }
}
