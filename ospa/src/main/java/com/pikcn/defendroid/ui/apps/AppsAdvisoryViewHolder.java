package com.pikcn.defendroid.ui.apps;

import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.app.AppsScanResult;
import com.pikcn.defendroid.databinding.FragmentAppsAdvisoryBinding;

final class AppsAdvisoryViewHolder extends RecyclerView.ViewHolder {
    private final ImageView icon;
    private final TextView title;
    private final TextView description;

    AppsAdvisoryViewHolder(@NonNull FragmentAppsAdvisoryBinding binding) {
        super(binding.getRoot());
        title = binding.appAdvName;
        icon = binding.appAdvIcon;
        description = binding.appAdvDesc;
    }

    void bind(@NonNull AppsScanResult item) {
        title.setText(item.getDisplayName());
        icon.setImageDrawable(item.getIcon());
        description.setText(item.getDescription());
    }

    @NonNull
    @Override
    public String toString() {
        return super.toString() + " '" + title.getText() + "'";
    }
}
