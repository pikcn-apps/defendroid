package com.pikcn.defendroid.app;

import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;

public final class AppsScanResult {
    private final Drawable icon;
    private final String displayName;
    private final String description;


    AppsScanResult(@NonNull String appName, @NonNull String packageName,
                   @NonNull String description, @NonNull Drawable icon) {
        this.displayName = appName + " (" + packageName + ")";
        this.description = description;
        this.icon = icon;
    }

    @NonNull
    public Drawable getIcon() {
        return icon;
    }

    @NonNull
    public String getDisplayName() {
        return displayName;
    }

    @NonNull
    public String getDescription() {
        return description;
    }
}
