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

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.InstallSourceInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.text.TextUtils;
import android.util.Log;
import android.view.inputmethod.InputMethod;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.pikcn.defendroid.BuildConfig;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class AppsScanner {
    private static final String GOOGLE_PLAY_PACKAGE = "com.android.vending";
    private static final String DATA_APP_DIR = "/data/app/";
    private static final int DISABLED_COMPONENT_FLAGS = PackageManager.MATCH_DISABLED_COMPONENTS
            | PackageManager.MATCH_DISABLED_UNTIL_USED_COMPONENTS;

    private AppsScanner()  { throw new UnsupportedOperationException(); }
    static List<AppsScanResult> appAnalysis(final Context context,
                                             final boolean includeSystemApps,
                                             final boolean skipDisabledApps) {
        return getAppList(context.getPackageManager(), getInstalledInputMethodPackages(context),
                includeSystemApps, skipDisabledApps);
    }

    private static List<AppsScanResult> getAppList(PackageManager pm,
                                                    Set<String> inputMethodPackages,
                                                    boolean includeSystemApps,
                                                    boolean skipDisabledApps) {
        List<PackageInfo> packList = getInstalledPackages(pm);
        List<AppsScanResult> apps = new ArrayList<>();

        for (PackageInfo packInfo : packList) {
            if (packInfo.applicationInfo != null
                    && (includeSystemApps || !isSystemPackage(packInfo.applicationInfo))) {
                try {
                    final boolean isDisabled = isDisabledPackage(pm, packInfo);
                    if (skipDisabledApps && isDisabled) {
                        continue;
                    }
                    AppDetail app = getAppDetail(pm, packInfo, inputMethodPackages, isDisabled);
                    app.compute();
                    if (app.isUnsafe()) {
                        apps.add(app.toModel(packInfo.applicationInfo.loadIcon(pm)));
                    }
                } catch (RuntimeException e) {
                    apps.add(createInspectionFailure(pm, packInfo));
                    if (BuildConfig.DEBUG) {
                        Log.d(AppsScanner.class.getCanonicalName(),
                                "Cannot inspect " + packInfo.packageName, e);
                    }
                }
            }
        }
        apps.sort(Comparator
                .comparing(AppsScanResult::appName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(AppsScanResult::packageName));
        return apps;
    }

    private static AppsScanResult createInspectionFailure(PackageManager pm,
                                                           PackageInfo packInfo) {
        final String packageName = TextUtils.isEmpty(packInfo.packageName) ? "Unknown package" : packInfo.packageName;
        final AppDetail app = new AppDetail();
        app.packageName = packageName;
        app.appName = packageName;
        app.inspectionFailed = true;
        return app.toModel(pm.getDefaultActivityIcon());
    }

    private static List<PackageInfo> getInstalledPackages(final PackageManager pm) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(DroidHelper.FLAGS));
        } else {
            return pm.getInstalledPackages(DroidHelper.FLAGS);
        }
    }

    private static AppDetail getAppDetail(PackageManager pm, PackageInfo packInfo,
                                          Set<String> inputMethodPackages,
                                          boolean isDisabled) {
        AppDetail app = new AppDetail();
        populateAppInfo(pm, app, packInfo, isDisabled);
        // CIS_Google_Android_Benchmark_v1.6.0 - 1.27 //
        app.isThirdPartyKeyboard = !app.isSystemApp
                && (inputMethodPackages.contains(app.packageName)
                || (isDisabled && declaresInputMethod(pm, app.packageName)));
        populateInstallSourceInfo(pm, app);
        final PackageInfo componentInfo = isDisabled
                ? getPackageInfoWithDisabledComponents(pm, packInfo)
                : packInfo;
        populateDeviceAdminInfo(app, componentInfo);
        populateAccessibilityInfo(app, componentInfo);
        populatePermissionInfo(pm, app, packInfo);
        return app;
    }

    private static boolean declaresInputMethod(PackageManager pm, String packageName) {
        final Intent intent = new Intent(InputMethod.SERVICE_INTERFACE)
                .setPackage(packageName);
        final int flags = DISABLED_COMPONENT_FLAGS
                | PackageManager.GET_META_DATA
                | PackageManager.MATCH_DIRECT_BOOT_AWARE
                | PackageManager.MATCH_DIRECT_BOOT_UNAWARE;

        final List<ResolveInfo> services;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            services = pm.queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(flags));
        } else {
            services = pm.queryIntentServices(intent, flags);
        }

        for (ResolveInfo result : services) {
            final ServiceInfo service = result.serviceInfo;
            if (service != null
                    && Manifest.permission.BIND_INPUT_METHOD.equals(service.permission)
                    && service.metaData != null
                    && service.metaData.getInt(InputMethod.SERVICE_META_DATA, 0) != 0) {
                return true;
            }
        }
        return false;
    }

    // A disabled package lists its services and receivers only under the match flags.
    private static PackageInfo getPackageInfoWithDisabledComponents(PackageManager pm,
                                                                    PackageInfo packInfo) {
        final int flags = DroidHelper.FLAGS | DISABLED_COMPONENT_FLAGS;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return pm.getPackageInfo(packInfo.packageName,
                        PackageManager.PackageInfoFlags.of(flags));
            } else {
                return pm.getPackageInfo(packInfo.packageName, flags);
            }
        } catch (PackageManager.NameNotFoundException e) {
            if (BuildConfig.DEBUG) {
                Log.d(AppsScanner.class.getCanonicalName(),
                        "Cannot resolve " + packInfo.packageName, e);
            }
            return packInfo;
        }
    }

    private static Set<String> getInstalledInputMethodPackages(final Context context) {
        final Set<String> packageNames = new HashSet<>();
        final InputMethodManager inputMethodManager =
                context.getSystemService(InputMethodManager.class);
        if (inputMethodManager != null) {
            for (InputMethodInfo inputMethod : inputMethodManager.getInputMethodList()) {
                packageNames.add(inputMethod.getPackageName());
            }
        }
        return packageNames;
    }

    private static void populatePermissionInfo(PackageManager pm, AppDetail app,
                                               PackageInfo packInfo) {
        final String[] requestedPermissions = packInfo.requestedPermissions;
        final boolean hasInternetAccess = pm.checkPermission(
                Manifest.permission.INTERNET, app.packageName)
                == PackageManager.PERMISSION_GRANTED;
        if (requestedPermissions != null) {
            for (String permission : requestedPermissions) {
                // CIS_Google_Android_Benchmark_v1.6.0 - 1.10 //
                if (Manifest.permission.INSTALL_PACKAGES.equals(permission)
                        || Manifest.permission.REQUEST_INSTALL_PACKAGES.equals(permission)) {
                    app.requestsInstallPackages = true;
                    break;
                }
            }

            // CIS_Google_Android_Benchmark_v1.6.0 - 1.25 //
            populateGrantedDangerousPermissions(pm, app, requestedPermissions,
                    packInfo.requestedPermissionsFlags);
        }
        app.hasInternetAccess = hasInternetAccess;
        app.usesClearTextTraffic = hasInternetAccess && packInfo.applicationInfo != null
                && ((packInfo.applicationInfo.flags
                & ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) > 0);
    }

    private static void populateGrantedDangerousPermissions(PackageManager pm, AppDetail app,
                                                              String[] requestedPermissions,
                                                              int[] requestedPermissionFlags) {
        if (requestedPermissionFlags == null) {
            return;
        }

        final int permissionCount = Math.min(requestedPermissions.length,
                requestedPermissionFlags.length);
        for (int index = 0; index < permissionCount; index++) {
            if ((requestedPermissionFlags[index]
                    & PackageInfo.REQUESTED_PERMISSION_GRANTED) == 0) {
                continue;
            }

            final String permissionName = requestedPermissions[index];
            if (permissionName == null || permissionName.isEmpty()) {
                continue;
            }
            // Granted without a prompt to legacy targets and by roles, and exposes no user data.
            if (Manifest.permission.POST_NOTIFICATIONS.equals(permissionName)) {
                continue;
            }

            try {
                final PermissionInfo permissionInfo = getPermissionInfo(pm, permissionName);
                if (permissionInfo.getProtection() == PermissionInfo.PROTECTION_DANGEROUS) {
                    final String label = PackageMetadataSanitizer.sanitizeLabel(
                            permissionInfo.loadLabel(pm), permissionName);
                    app.grantedDangerousPermissionLabels.add(label.equals(permissionName)
                            ? permissionName : label + " (" + permissionName + ")");
                }
            } catch (PackageManager.NameNotFoundException | SecurityException e) {
                if (BuildConfig.DEBUG) {
                    Log.d(AppsScanner.class.getCanonicalName(),
                            "Cannot resolve permission " + permissionName, e);
                }
            }
        }
    }

    private static PermissionInfo getPermissionInfo(PackageManager pm, String permissionName)
            throws PackageManager.NameNotFoundException {
        return pm.getPermissionInfo(permissionName, 0);
    }

    private static void populateDeviceAdminInfo(final AppDetail app, final PackageInfo packInfo) {
        if (packInfo.receivers != null) {
            for (ActivityInfo info : packInfo.receivers) {
                if ("android.permission.BIND_DEVICE_ADMIN".equals(info.permission)
                        || (info.metaData != null
                        && info.metaData.getInt("android.app.device_admin", 0) != 0)) {
                    app.usesDeviceAdmin = true;
                }
            }
        }
    }
    private static void populateAccessibilityInfo(final AppDetail app, final PackageInfo packInfo) {
        if (packInfo.services != null) {
            for (ServiceInfo info : packInfo.services) {
                if ("android.permission.BIND_ACCESSIBILITY_SERVICE".equals(info.permission)
                        || (info.metaData != null
                        && info.metaData.getInt("android.accessibilityservice", 0) != 0)) {
                    app.usesAccessibilityService = true;
                }
            }
        }
    }

    private static void populateInstallSourceInfo(PackageManager pm, AppDetail app) {
        try {
            final Set<String> installers =
                    getInstallers(pm.getInstallSourceInfo(app.packageName));
            if (installers.isEmpty()) {
                // Empty records also cover preloads and older adb installs, so none is inferred.
                app.installSource = app.isSystemApp || app.isPreloaded
                        ? AppDetail.InstallSource.BUNDLED
                        : AppDetail.InstallSource.UNRECORDED;
                return;
            }
            app.installSource = installers.size() == 1
                    && installers.contains(GOOGLE_PLAY_PACKAGE)
                    ? AppDetail.InstallSource.GOOGLE_PLAY
                    : AppDetail.InstallSource.OTHER_INSTALLER;
            for (String pkg : installers) {
                final String name = getAppNameFromPkgName(pm, pkg);
                app.installer.add(name == null ? pkg : name + " (" + pkg + ")");
            }
        } catch (PackageManager.NameNotFoundException e) {
            if (BuildConfig.DEBUG) {
                Log.d(AppsScanner.class.getCanonicalName(),
                        "Cannot resolve " + app.packageName, e);
            }
        }
    }

    @NonNull
    private static Set<String> getInstallers(InstallSourceInfo installer) {
        final HashSet<String> installers = new HashSet<>();
        if (installer.getInitiatingPackageName() != null) {
            installers.add(installer.getInitiatingPackageName());
        }
        if (installer.getInstallingPackageName() != null) {
            installers.add(installer.getInstallingPackageName());
        }
        if (installer.getOriginatingPackageName() != null) {
            installers.add(installer.getOriginatingPackageName());
        }
        if (Build.VERSION.SDK_INT >= 34 && installer.getUpdateOwnerPackageName() != null) {
            installers.add(installer.getUpdateOwnerPackageName());
        }
        return installers;
    }

    private static void populateAppInfo(PackageManager pm, AppDetail app, PackageInfo packInfo,
                                        boolean isDisabled) {
        if (packInfo.applicationInfo != null) {
            app.packageName = packInfo.applicationInfo.packageName;
            app.appName = PackageMetadataSanitizer.sanitizeLabel(
                    packInfo.applicationInfo.loadLabel(pm), packInfo.applicationInfo.packageName);
            app.targetSdkVersion = packInfo.applicationInfo.targetSdkVersion;
            app.compileSdkVersion = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                    ? packInfo.applicationInfo.compileSdkVersion
                    : 0;
            app.isSystemApp = isSystemPackage(packInfo.applicationInfo);
            app.isPreloaded = isPreloadedPackage(packInfo.applicationInfo);
            app.isDisabled = isDisabled;
            app.isSuspended = isSuspendedPackage(packInfo.applicationInfo);
            app.isUnlaunchable = !hasLauncherActivity(pm, app.packageName, isDisabled);
        }
    }

    private static boolean hasLauncherActivity(PackageManager pm, String packageName,
                                               boolean isDisabled) {
        // Enabled packages are queried without the flags so a self-hidden launcher still counts.
        final int flags = isDisabled ? DISABLED_COMPONENT_FLAGS : 0;
        return hasMainActivity(pm, packageName, Intent.CATEGORY_LAUNCHER, flags)
                || hasMainActivity(pm, packageName, Intent.CATEGORY_INFO, flags);
    }

    private static boolean hasMainActivity(PackageManager pm, String packageName,
                                           String category, int flags) {
        final Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(category)
                .setPackage(packageName);
        final List<ResolveInfo> activities;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activities = pm.queryIntentActivities(intent,
                    PackageManager.ResolveInfoFlags.of(flags));
        } else {
            activities = pm.queryIntentActivities(intent, flags);
        }
        return !activities.isEmpty();
    }

    @Nullable
    private static String getAppNameFromPkgName(PackageManager packageManager, String packageName) {
        try {
            ApplicationInfo info = packageManager.getApplicationInfo(packageName,
                    PackageManager.GET_META_DATA);
            return PackageMetadataSanitizer.sanitizeLabel(
                    packageManager.getApplicationLabel(info), packageName);
        } catch (PackageManager.NameNotFoundException e) {
            if (BuildConfig.DEBUG) {
                Log.d(AppsScanner.class.getCanonicalName(), "Cannot resolve " + packageName, e);
            }
        }
        return null;
    }

    private static boolean isDisabledPackage(PackageManager pm, PackageInfo packInfo) {
        if (packInfo.applicationInfo != null && !packInfo.applicationInfo.enabled) {
            return true;
        }
        try {
            return switch (pm.getApplicationEnabledSetting(packInfo.packageName)) {
                case PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                     PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
                     PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED -> true;
                default -> false;
            };
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static boolean isSuspendedPackage(ApplicationInfo pkgInfo) {
        return (pkgInfo.flags & ApplicationInfo.FLAG_SUSPENDED) != 0;
    }

    private static boolean isSystemPackage(ApplicationInfo pkgInfo) {
        return (pkgInfo.flags
                & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0;
    }

    // Install sessions unpack under /data/app/~~<hash>/<pkg>-<hash>/ since Android 11 and under
    // /data/app/<pkg>-<hash>/ before it; any other directory name was placed by the factory image.
    private static boolean isPreloadedPackage(ApplicationInfo pkgInfo) {
        final String sourceDir = pkgInfo.sourceDir;
        if (sourceDir == null || !sourceDir.startsWith(DATA_APP_DIR)) {
            return false;
        }
        final String relativePath = sourceDir.substring(DATA_APP_DIR.length());
        return !relativePath.isEmpty() && !relativePath.startsWith("~~")
                && !relativePath.startsWith(pkgInfo.packageName + "-");
    }
}
