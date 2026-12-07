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

public record AppsScanResult(Drawable icon, String appName, String packageName, String description,
                             Set<AdvisoryCategory> categories, boolean disabled,
                             boolean suspended) {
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

    AppsScanResult(@NonNull String appName, @NonNull String packageName,
                   @NonNull String description, @NonNull Drawable icon,
                   @NonNull Set<AdvisoryCategory> categories,
                   boolean disabled, boolean suspended) {
        this(icon, appName, packageName, description, Collections.unmodifiableSet(EnumSet.copyOf(categories)), disabled, suspended);
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("An advisory result must contain a finding");
        }
    }

    @Override
    @NonNull
    public Drawable icon() {
        return icon;
    }

    @Override
    @NonNull
    public String appName() {
        return appName;
    }

    @Override
    @NonNull
    public String packageName() {
        return packageName;
    }

    @Override
    @NonNull
    public String description() {
        return description;
    }

    @Override
    @NonNull
    public Set<AdvisoryCategory> categories() {
        return categories;
    }
}
