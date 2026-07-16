package com.pikcn.defendroid.ui.settings;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.app.SettingsScanResult;
import com.pikcn.defendroid.databinding.FragmentSettingsAdvisoryBinding;

import java.util.List;

final class SettingsAdvisoryRecyclerViewAdapter extends RecyclerView.Adapter<SettingsAdvisoryViewHolder> {
    private final List<SettingsScanResult> mValues;

    SettingsAdvisoryRecyclerViewAdapter(@NonNull List<SettingsScanResult> items) {
        mValues = items;
    }

    @NonNull
    @Override
    public SettingsAdvisoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        @NonNull final FragmentSettingsAdvisoryBinding view = FragmentSettingsAdvisoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SettingsAdvisoryViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull final SettingsAdvisoryViewHolder holder, int position) {
        holder.bind(mValues.get(position));
    }

    @Override
    public int getItemCount() {
        return mValues.size();
    }
}
