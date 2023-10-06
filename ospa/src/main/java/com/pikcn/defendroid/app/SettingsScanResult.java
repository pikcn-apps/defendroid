package com.pikcn.defendroid.app;

import android.os.Parcelable;
import android.view.View;

public class SettingsScanResult implements View.OnClickListener {
    private final String title;
    private final String description;
    private final String severity;
    private Parcelable launchIntent;

    public SettingsScanResult(final String title, final String description, final String severity) {
        this.title = title;
        this.description = description;
        this.severity = severity;
    }


    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getSeverity() {
        return severity;
    }

    @Override
    public void onClick(View view) {
        System.out.println("Clicked: " + title + " ~ " + description);
    }
}
