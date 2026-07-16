package com.pikcn.defendroid.app;

import androidx.annotation.NonNull;

public final class SettingsScanResult {
    private final String title;
    private final String description;

    SettingsScanResult(@NonNull final String title, @NonNull final String description) {
        this.title = title;
        this.description = description;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    @NonNull
    public String getDescription() {
        return description;
    }
}
