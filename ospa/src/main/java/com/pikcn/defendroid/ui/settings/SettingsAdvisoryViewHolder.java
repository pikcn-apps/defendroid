package com.pikcn.defendroid.ui.settings;

import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.app.SettingsScanResult;
import com.pikcn.defendroid.databinding.FragmentSettingsAdvisoryBinding;

final class SettingsAdvisoryViewHolder extends RecyclerView.ViewHolder {
    private final TextView title;
    private final TextView description;

    SettingsAdvisoryViewHolder(@NonNull FragmentSettingsAdvisoryBinding binding) {
        super(binding.getRoot());
        title = binding.resultTitle;
        description = binding.resultDesc;
    }

    void bind(@NonNull SettingsScanResult item) {
        title.setText(item.getTitle());
        description.setText(item.getDescription());
    }

    @NonNull
    @Override
    public String toString() {
        return super.toString() + " '" + title.getText() + " ~ " + description.getText() + "'";
    }
}
