package com.pikcn.defendroid.app;

import androidx.annotation.NonNull;

public final class SettingsScanResult {
    public enum Category {
        SYSTEM_UPDATE,
        LOCK_AND_CREDENTIALS,
        DEVELOPER_ACCESS,
        DEVICE_INTEGRITY,
        DATE_AND_TIME,
        SCREEN_TIMEOUT,
        BLUETOOTH,
        USER_PROFILES,
        LOCATION_SCANNING
    }

    private final Category category;
    private final String title;
    private final String description;

    SettingsScanResult(@NonNull final Category category, @NonNull final String title,
                       @NonNull final String description) {
        this.category = category;
        this.title = title;
        this.description = description;
    }

    @NonNull
    public Category getCategory() {
        return category;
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
