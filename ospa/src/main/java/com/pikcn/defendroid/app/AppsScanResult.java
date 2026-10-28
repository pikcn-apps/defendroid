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

import androidx.annotation.NonNull;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public final class AppsScanResult {
    public enum AdvisoryCategory {
        INSPECTION_ERROR,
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
    private final boolean disabled;
    private final boolean suspended;


    AppsScanResult(@NonNull String appName, @NonNull String packageName,
                   @NonNull String description, @NonNull Drawable icon,
                   @NonNull Set<AdvisoryCategory> categories,
                   boolean disabled, boolean suspended) {
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("An advisory result must contain a finding");
        }
        this.appName = appName;
        this.packageName = packageName;
        this.description = description;
        this.icon = icon;
        this.categories = Collections.unmodifiableSet(EnumSet.copyOf(categories));
        this.disabled = disabled;
        this.suspended = suspended;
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

    public boolean isDisabled() {
        return disabled;
    }

    public boolean isSuspended() {
        return suspended;
    }
}
