package com.pikcn.defendroid;

import android.annotation.SuppressLint;
import android.app.Application;

/** Applies process-wide UI preferences before the first activity is created. */
@SuppressLint("Registered") // The debug manifest intentionally substitutes a diagnostic subclass.
public class DefendroidApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemePreference.applySaved(this);
    }
}
