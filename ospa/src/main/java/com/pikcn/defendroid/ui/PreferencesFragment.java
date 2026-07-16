package com.pikcn.defendroid.ui;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.pikcn.defendroid.BuildConfig;
import com.pikcn.defendroid.R;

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
            preferenceManager.getSharedPreferences().getAll();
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

        final Preference versionPref = findPreference("application_version");
        if (versionPref != null) {
            versionPref.setTitle("Application Version: " + BuildConfig.VERSION_NAME
                    + " (" + BuildConfig.VERSION_CODE + ")");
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
        if ("open_source_licenses".equals(preferenceKey)) {
            final Activity activity = getActivity();
            if (activity == null) {
                return false;
            }
            final NavController navController = Navigation.findNavController(
                    activity, R.id.nav_host_fragment_content_main);
            navController.navigate(R.id.nav_licences);
            return true;
        }

        final String url = switch (preferenceKey) {
            case "application_version" ->
                    "https://play.google.com/store/apps/details?id=com.pikcn.defendroid";
            case "privacy_policy" ->
                    "https://pikcn.com/documents/defendroid-privacy-policy.html";
            case "application_source_code" -> "https://gitlab.com/pikcn/defendroid";
            case "about_pikcn" -> "https://pikcn.com/about/";
            case null, default -> null;
        };
        if (url == null) {
            return false;
        }

        final Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(intent);
            return true;
        } catch (ActivityNotFoundException e) {
            if (BuildConfig.DEBUG) {
                Log.d(PreferencesFragment.class.getCanonicalName(),
                        "No application can open the selected link", e);
            }
            return false;
        }
    }
}
