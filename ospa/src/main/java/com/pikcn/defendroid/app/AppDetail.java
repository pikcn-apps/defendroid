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
    String appName = "";
    String packageName = "";
    boolean isSystemApp;
    int targetSdkVersion;
    int compileSdkVersion;

    final Set<String> installer = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    boolean usesClearTextTraffic;
    boolean usesAccessibilityService;
    boolean usesDeviceAdmin;
    private boolean isOld;
    private boolean unverifiedSource;
    boolean isUnlaunchable;
    boolean requestsInstallPackages;
    boolean isThirdPartyKeyboard;
    final Set<String> grantedDangerousPermissionLabels =
            new TreeSet<>(String.CASE_INSENSITIVE_ORDER);


    void compute() {
        isOld = (targetSdkVersion > 0 && Build.VERSION.SDK_INT - targetSdkVersion > 2)
                || (compileSdkVersion > 0 && Build.VERSION.SDK_INT - compileSdkVersion > 2);
        unverifiedSource = !isVerifiedSource();
    }

    private boolean isVerifiedSource() {
        for (String source : installer) {
            if (!source.equals("com.android.vending") && !source.endsWith("(com.android.vending)")) {
                return false;
            }
        }
        return true;
    }


    boolean isUnsafe() {
        return isOld || unverifiedSource || usesClearTextTraffic || usesAccessibilityService
                || usesDeviceAdmin || (isUnlaunchable && !isSystemApp) || requestsInstallPackages
                || isThirdPartyKeyboard || !grantedDangerousPermissionLabels.isEmpty();
    }

    @NonNull
    @Override
    public String toString() {
        List<String> messages = getMessages();
        if (messages.isEmpty()) {
            return "This app is safe";
        } else {
            return String.join(System.lineSeparator(), messages);
        }
    }

    private List<String> getMessages() {
        List<String> messages = new ArrayList<>();
        if (isOld) {
            if (compileSdkVersion == targetSdkVersion || compileSdkVersion == 0) {
                messages.add("App made for " + DroidHelper.getOsName(targetSdkVersion)
                        + ", your system is " + DroidHelper.getOsName(Build.VERSION.SDK_INT) + ".");
            } else if (compileSdkVersion < targetSdkVersion) {
                messages.add("App compiled for " + DroidHelper.getOsName(compileSdkVersion)
                        + ", your system is " + DroidHelper.getOsName(Build.VERSION.SDK_INT) + ".");
            } else {
                messages.add("App made for " + DroidHelper.getOsName(targetSdkVersion)
                        + ", your system is " + DroidHelper.getOsName(Build.VERSION.SDK_INT) + ".");
            }
        }
        if (unverifiedSource) {
            // App not from Play Store, but installed via adb.
            final String installerName = installer.size() == 1
                    ? installer.iterator().next()
                    : installer.toString();
            messages.add("App not from Play Store, installed via " + installerName + ".");
        }

        if (usesClearTextTraffic) {
            messages.add("App may use insecure networking.");
        }

        if (usesAccessibilityService) {
            messages.add("App may misuse Accessibility Services.");
        }

        if (usesDeviceAdmin) {
            messages.add("App uses deprecated, insecure device admin features.");
        }

        if (isUnlaunchable && !isSystemApp) {
            messages.add("Hidden app.");
        }

        if (requestsInstallPackages) {
            messages.add("App requests permission to install unknown apps.");
        }

        if (!grantedDangerousPermissionLabels.isEmpty()) {
            messages.add("Review granted sensitive permissions.");
        }

        if (isThirdPartyKeyboard) {
            messages.add("App provides a third-party keyboard. Review whether it is approved.");
        }

        return messages;
    }

    AppsScanResult toModel(Drawable icon) {
        final List<String> messages = getMessages();
        return new AppsScanResult(appName, packageName,
                String.join(System.lineSeparator(), messages), icon,
                getAdvisoryCategories());
    }

    private Set<AppsScanResult.AdvisoryCategory> getAdvisoryCategories() {
        final Set<AppsScanResult.AdvisoryCategory> categories =
                EnumSet.noneOf(AppsScanResult.AdvisoryCategory.class);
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
        if (usesClearTextTraffic) {
            categories.add(AppsScanResult.AdvisoryCategory.NETWORK);
        }
        if (unverifiedSource) {
            categories.add(AppsScanResult.AdvisoryCategory.INSTALL_SOURCE);
        }
        if (isOld) {
            categories.add(AppsScanResult.AdvisoryCategory.COMPATIBILITY);
        }
        if (isUnlaunchable && !isSystemApp) {
            categories.add(AppsScanResult.AdvisoryCategory.HIDDEN_APP);
        }
        return categories;
    }
}
