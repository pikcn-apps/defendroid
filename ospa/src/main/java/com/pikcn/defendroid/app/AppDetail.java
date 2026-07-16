package com.pikcn.defendroid.app;

import android.graphics.drawable.Drawable;
import android.os.Build;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

final class AppDetail {
    String appName = "";
    String packageName = "";
    boolean isSystemApp;
    int targetSdkVersion;
    int compileSdkVersion;

    final Set<String> installer = new HashSet<>();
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
                        + ", your system is Android " + DroidHelper.getOsName(Build.VERSION.SDK_INT) + ".");
            } else if (compileSdkVersion < targetSdkVersion) {
                messages.add("App compiled for " + DroidHelper.getOsName(compileSdkVersion)
                        + ", your system is Android " + DroidHelper.getOsName(Build.VERSION.SDK_INT) + ".");
            } else {
                messages.add("App compiled for " + DroidHelper.getOsName(targetSdkVersion)
                        + ", your system is Android " + DroidHelper.getOsName(Build.VERSION.SDK_INT) + ".");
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

        if (isUnlaunchable) {
            messages.add("Hidden App.");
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
        return new AppsScanResult(appName, packageName, this.toString(), icon);
    }
}
