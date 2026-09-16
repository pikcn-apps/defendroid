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

package com.pikcn.defendroid;

import android.content.Context;
import android.os.StrictMode;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;

/** Maps the persisted appearance preference to AppCompat's process-wide night mode. */
public final class ThemePreference {
    public static final String KEY = "app_theme";
    public static final String VALUE_SYSTEM = "system";
    public static final String VALUE_LIGHT = "light";
    public static final String VALUE_DARK = "dark";

    private ThemePreference() {
    }

    public static void applySaved(@NonNull final Context context) {
        // The saved mode must be known before the first Activity is created to avoid a visible
        // light/dark-theme flash. Keep this one tiny startup read explicit and narrowly scoped.
        final StrictMode.ThreadPolicy previousPolicy = StrictMode.allowThreadDiskReads();
        final String value;
        try {
            value = PreferenceManager.getDefaultSharedPreferences(context)
                    .getString(KEY, VALUE_SYSTEM);
        } finally {
            StrictMode.setThreadPolicy(previousPolicy);
        }
        if (!apply(value)) {
            apply(VALUE_SYSTEM);
        }
    }

    public static boolean apply(@Nullable final String value) {
        final int mode;
        if (value == null || VALUE_SYSTEM.equals(value)) {
            mode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        } else if (VALUE_LIGHT.equals(value)) {
            mode = AppCompatDelegate.MODE_NIGHT_NO;
        } else if (VALUE_DARK.equals(value)) {
            mode = AppCompatDelegate.MODE_NIGHT_YES;
        } else {
            return false;
        }

        if (AppCompatDelegate.getDefaultNightMode() != mode) {
            AppCompatDelegate.setDefaultNightMode(mode);
        }
        return true;
    }

    public static boolean isSupported(@Nullable final String value) {
        return VALUE_SYSTEM.equals(value)
                || VALUE_LIGHT.equals(value)
                || VALUE_DARK.equals(value);
    }
}
