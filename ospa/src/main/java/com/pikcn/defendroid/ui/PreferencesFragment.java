package com.pikcn.defendroid.ui;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.pikcn.defendroid.R;

public class PreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey);
    }

    @Override
    public void onStart() {
        super.onStart();
        Preference versionPref = findPreference("application_version");
        if(versionPref!=null)
        {
            try {
                Context context = getContext();
                if(context!=null)
                {
                    PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
                    versionPref.setTitle("Application Version: " + packageInfo.versionName + " (" + packageInfo.getLongVersionCode() + ")");
                }

            } catch (PackageManager.NameNotFoundException e) {
                throw new RuntimeException(e);
            }

        }
    }
}