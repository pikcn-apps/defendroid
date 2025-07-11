package com.pikcn.defendroid.app;

import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;

import com.pikcn.defendroid.BuildConfig;

public class AppsScanResult implements View.OnClickListener {
    private final Drawable icon;
    private final String displayName;
    private final String description;


    public AppsScanResult(String appName, String packageName, String description, Drawable icon) {
        this.displayName = appName + " (" + packageName + ")";
        this.description = description;
        this.icon = icon;
    }

    @Override
    public void onClick(final View view) {
        if(BuildConfig.DEBUG) Log.d(AppsScanResult.class.getCanonicalName(), "Clicked: " + view.getClass().getCanonicalName());
    }

    public Drawable getIcon() {
        return icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
