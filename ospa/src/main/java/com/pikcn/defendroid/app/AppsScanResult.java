package com.pikcn.defendroid.app;

import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class AppsScanResult {
    public enum AdvisoryCategory {
        ACCESSIBILITY,
        DEVICE_ADMIN,
        APP_INSTALLATION,
        KEYBOARD,
        SENSITIVE_PERMISSIONS,
        NETWORK,
        INSTALL_SOURCE,
        COMPATIBILITY,
        HIDDEN_APP
    }

    private final Drawable icon;
    private final String appName;
    private final String packageName;
    private final String description;
    private final Set<AdvisoryCategory> categories;


    AppsScanResult(@NonNull String appName, @NonNull String packageName,
                   @NonNull String description, @NonNull Drawable icon,
                   @NonNull Set<AdvisoryCategory> categories) {
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("An advisory result must contain a finding");
        }
        this.appName = appName;
        this.packageName = packageName;
        this.description = description;
        this.icon = icon;
        this.categories = Collections.unmodifiableSet(EnumSet.copyOf(categories));
    }

    @NonNull
    public Drawable getIcon() {
        return icon;
    }

    @NonNull
    public String getAppName() {
        return appName;
    }

    @NonNull
    public String getPackageName() {
        return packageName;
    }

    @NonNull
    public String getDisplayName() {
        return appName + " (" + packageName + ")";
    }

    @NonNull
    public String getDescription() {
        return description;
    }

    @NonNull
    public Set<AdvisoryCategory> getCategories() {
        return categories;
    }
}
