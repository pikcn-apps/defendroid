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

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.databinding.FragmentAdvisorySummaryBinding;

public final class AdvisorySummaryRecyclerViewAdapter
        extends RecyclerView.Adapter<AdvisorySummaryRecyclerViewAdapter.ViewHolder> {
    @DrawableRes
    private final int iconResource;
    @NonNull
    private final CharSequence title;
    @NonNull
    private final CharSequence count;
    @NonNull
    private final CharSequence description;

    public AdvisorySummaryRecyclerViewAdapter(@DrawableRes final int iconResource,
                                              @NonNull final CharSequence title,
                                              @NonNull final CharSequence count,
                                              @NonNull final CharSequence description) {
        this.iconResource = iconResource;
        this.title = title;
        this.count = count;
        this.description = description;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull final ViewGroup parent, final int viewType) {
        return new ViewHolder(FragmentAdvisorySummaryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, final int position) {
        holder.binding.summaryIcon.setImageResource(iconResource);
        holder.binding.summaryTitle.setText(title);
        holder.binding.summaryCount.setText(count);
        holder.binding.summaryDescription.setText(description);
    }

    @Override
    public int getItemCount() {
        return 1;
    }

    public static final class ViewHolder extends RecyclerView.ViewHolder {
        @NonNull
        final FragmentAdvisorySummaryBinding binding;

        ViewHolder(@NonNull final FragmentAdvisorySummaryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
