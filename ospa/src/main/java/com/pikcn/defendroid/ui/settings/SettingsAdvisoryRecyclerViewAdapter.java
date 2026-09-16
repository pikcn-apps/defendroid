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
