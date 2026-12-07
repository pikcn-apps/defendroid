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

package com.pikcn.defendroid.ui;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.pikcn.defendroid.BuildConfig;
import com.pikcn.defendroid.R;
import com.pikcn.defendroid.ThemePreference;

public class PreferencesFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceClickListener {
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    @Nullable
    private String preferenceRootKey;
    private boolean preferenceStoreLoaded;

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        preferenceRootKey = rootKey;
        final PreferenceManager preferenceManager = getPreferenceManager();
        final Thread preferenceThread = new Thread(() -> {
            // Initialize and load the Activity-scoped store before preference inflation uses it.
            final SharedPreferences sharedPreferences = preferenceManager.getSharedPreferences();
            if (sharedPreferences != null) {
                sharedPreferences.getAll();
            }
            MAIN_HANDLER.post(() -> {
                preferenceStoreLoaded = true;
                showPreferences();
            });
        }, "Defendroid preferences read");
        preferenceThread.start();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getListView().setClipToPadding(false);
        getListView().setPadding(
                getListView().getPaddingLeft(),
                getResources().getDimensionPixelSize(R.dimen.screen_vertical_padding),
                getListView().getPaddingRight(),
                getResources().getDimensionPixelSize(R.dimen.screen_vertical_padding));
        if (preferenceStoreLoaded) {
            showPreferences();
        }
    }

    private void showPreferences() {
        if (!isAdded() || getView() == null || getPreferenceScreen() != null
                || !preferenceStoreLoaded) {
            return;
        }

        setPreferencesFromResource(R.xml.root_preferences, preferenceRootKey);

        final Preference themePref = findPreference(ThemePreference.KEY);
        if (themePref != null) {
            themePref.setOnPreferenceChangeListener((preference, newValue) -> {
                if (!(newValue instanceof String selectedTheme)
                        || !ThemePreference.isSupported(selectedTheme)) {
                    return false;
                }
                // Let ListPreference persist the value before AppCompat recreates the activity.
                MAIN_HANDLER.post(() -> ThemePreference.apply(selectedTheme));
                return true;
            });
        }

        final Preference versionPref = findPreference("application_version");
        if (versionPref != null) {
            versionPref.setTitle(R.string.preferences_version_title);
            versionPref.setSummary(getString(R.string.preferences_version_value,
                    BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
            versionPref.setOnPreferenceClickListener(this);
        }

        final Preference srcPref = findPreference("application_source_code");
        if (srcPref != null) {
            srcPref.setOnPreferenceClickListener(this);
        }

        final Preference privacyPolicy = findPreference("privacy_policy");
        if (privacyPolicy != null) {
            privacyPolicy.setOnPreferenceClickListener(this);
        }

        final Preference aboutPref = findPreference("about_pikcn");
        if (aboutPref != null) {
            aboutPref.setOnPreferenceClickListener(this);
        }

        final Preference licPref = findPreference("open_source_licenses");
        if (licPref != null) {
            licPref.setOnPreferenceClickListener(this);
        }
    }

    @Override
    public boolean onPreferenceClick(@NonNull Preference preference) {
        final String preferenceKey = preference.getKey();
        final int documentDestination = switch (preferenceKey) {
            case "open_source_licenses" -> R.id.nav_licences;
            case "privacy_policy" -> R.id.nav_privacy_policy;
            case null, default -> 0;
        };
        if (documentDestination != 0) {
            final Activity activity = getActivity();
            if (activity == null) {
                return false;
            }
            final NavController navController = Navigation.findNavController(
                    activity, R.id.nav_host_fragment_content_main);
            navController.navigate(documentDestination);
            return true;
        }

        final String url = switch (preferenceKey) {
            case "application_version" ->
                    "https://play.google.com/store/apps/details?id=com.pikcn.defendroid";
            case "application_source_code" -> "https://gitlab.com/pikcn-apps/defendroid";
            case "about_pikcn" -> "https://www.pikcn.com/about/";
            case null, default -> null;
        };
        if (url == null) {
            return false;
        }

        final Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            if (BuildConfig.DEBUG) {
                Log.d(PreferencesFragment.class.getCanonicalName(),
                        "No application can open the selected link", e);
            }
            Toast.makeText(requireContext(), R.string.external_link_unavailable,
                    Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}
