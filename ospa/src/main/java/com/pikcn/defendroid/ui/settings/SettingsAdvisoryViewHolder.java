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

import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.R;
import com.pikcn.defendroid.app.SettingsScanResult;
import com.pikcn.defendroid.databinding.FragmentSettingsAdvisoryBinding;
import com.pikcn.defendroid.ui.AdvisoryPalette;

final class SettingsAdvisoryViewHolder extends RecyclerView.ViewHolder {
    private final TextView title;
    private final TextView description;
    private final TextView category;
    private final ImageView categoryIcon;
    private final View categoryIconContainer;

    SettingsAdvisoryViewHolder(@NonNull FragmentSettingsAdvisoryBinding binding) {
        super(binding.getRoot());
        title = binding.resultTitle;
        description = binding.resultDesc;
        category = binding.settingCategoryBadge;
        categoryIcon = binding.settingCategoryIcon;
        categoryIconContainer = binding.settingIconContainer;
    }

    void bind(@NonNull SettingsScanResult item) {
        title.setText(item.getTitle());
        description.setText(item.getDescription());
        category.setText(categoryLabel(item.getCategory()));
        categoryIcon.setImageResource(categoryIcon(item.getCategory()));
        applyPalette(categoryPalette(item.getCategory()));
    }

    private void applyPalette(@NonNull AdvisoryPalette palette) {
        final ColorStateList accent = colorStateList(palette.getAccentColorRes());
        final ColorStateList container = colorStateList(palette.getContainerColorRes());
        categoryIcon.setImageTintList(accent);
        categoryIconContainer.setBackgroundTintList(container);
        category.setBackgroundTintList(container);
        category.setTextColor(colorStateList(palette.getOnContainerColorRes()));
    }

    @NonNull
    private ColorStateList colorStateList(int colorResource) {
        return ColorStateList.valueOf(ContextCompat.getColor(itemView.getContext(), colorResource));
    }

    @StringRes
    private static int categoryLabel(@NonNull SettingsScanResult.Category category) {
        return switch (category) {
            case SYSTEM_UPDATE -> R.string.settings_category_system_update;
            case LOCK_AND_CREDENTIALS -> R.string.settings_category_lock_credentials;
            case DEVELOPER_ACCESS -> R.string.settings_category_developer_access;
            case DEVICE_INTEGRITY -> R.string.settings_category_device_integrity;
            case DATE_AND_TIME -> R.string.settings_category_date_time;
            case SCREEN_TIMEOUT -> R.string.settings_category_screen_timeout;
            case BLUETOOTH -> R.string.settings_category_bluetooth;
            case USER_PROFILES -> R.string.settings_category_user_profiles;
            case LOCATION_SCANNING -> R.string.settings_category_location_scanning;
        };
    }

    @DrawableRes
    private static int categoryIcon(@NonNull SettingsScanResult.Category category) {
        return switch (category) {
            case SYSTEM_UPDATE -> R.drawable.ic_category_system_update;
            case LOCK_AND_CREDENTIALS -> R.drawable.ic_category_lock;
            case DEVELOPER_ACCESS -> R.drawable.ic_category_developer;
            case DEVICE_INTEGRITY -> R.drawable.ic_category_integrity;
            case DATE_AND_TIME -> R.drawable.ic_category_time;
            case SCREEN_TIMEOUT -> R.drawable.ic_category_display;
            case BLUETOOTH -> R.drawable.ic_category_bluetooth;
            case USER_PROFILES -> R.drawable.ic_category_profiles;
            case LOCATION_SCANNING -> R.drawable.ic_category_location;
        };
    }

    @NonNull
    private static AdvisoryPalette categoryPalette(
            @NonNull SettingsScanResult.Category category) {
        return switch (category) {
            case SYSTEM_UPDATE -> AdvisoryPalette.BLUE;
            case LOCK_AND_CREDENTIALS -> AdvisoryPalette.RED;
            case DEVELOPER_ACCESS -> AdvisoryPalette.PURPLE;
            case DEVICE_INTEGRITY -> AdvisoryPalette.ROSE;
            case DATE_AND_TIME -> AdvisoryPalette.TEAL;
            case SCREEN_TIMEOUT -> AdvisoryPalette.ORANGE;
            case BLUETOOTH -> AdvisoryPalette.INDIGO;
            case USER_PROFILES -> AdvisoryPalette.GREEN;
            case LOCATION_SCANNING -> AdvisoryPalette.AMBER;
        };
    }

    @NonNull
    @Override
    public String toString() {
        return super.toString() + " '" + title.getText() + " ~ " + description.getText() + "'";
    }
}
