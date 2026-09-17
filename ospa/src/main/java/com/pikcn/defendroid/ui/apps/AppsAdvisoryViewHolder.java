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

package com.pikcn.defendroid.ui.apps;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textview.MaterialTextView;
import com.pikcn.defendroid.R;
import com.pikcn.defendroid.app.AppsScanResult;
import com.pikcn.defendroid.databinding.FragmentAppsAdvisoryBinding;
import com.pikcn.defendroid.ui.AdvisoryPalette;

import java.util.ArrayList;
import java.util.List;

final class AppsAdvisoryViewHolder extends RecyclerView.ViewHolder {
    private static final int STATE_TAG_COUNT = 2;

    private final ImageView icon;
    private final TextView appName;
    private final TextView packageName;
    private final ChipGroup advisoryChips;
    private final TextView description;
    private final List<TextView> tags = new ArrayList<>(
            AppsScanResult.AdvisoryCategory.values().length + STATE_TAG_COUNT);

    AppsAdvisoryViewHolder(@NonNull FragmentAppsAdvisoryBinding binding) {
        super(binding.getRoot());
        appName = binding.appAdvName;
        packageName = binding.appAdvPackage;
        icon = binding.appAdvIcon;
        advisoryChips = binding.appAdvisoryChips;
        description = binding.appAdvDesc;
    }

    void bind(@NonNull AppsScanResult item) {
        appName.setText(item.getAppName());
        packageName.setText(item.getPackageName());
        icon.setImageDrawable(item.getIcon());
        bindTags(item);
        description.setText(item.getDescription());
        bindOpenSettingsAction(item.getPackageName());
    }

    private void bindTags(@NonNull AppsScanResult item) {
        final Context context = itemView.getContext();
        int tagIndex = 0;
        for (AppsScanResult.AdvisoryCategory category : item.getCategories()) {
            final AdvisoryPalette palette = getCategoryPalette(category);
            bindTag(context, tagIndex, getCategoryLabel(category),
                    palette.getContainerColorRes(), palette.getOnContainerColorRes());
            tagIndex++;
        }
        if (item.isDisabled()) {
            bindTag(context, tagIndex, R.string.app_state_disabled,
                    R.color.surface_container_highest, R.color.on_surface_variant);
            tagIndex++;
        }
        if (item.isSuspended()) {
            bindTag(context, tagIndex, R.string.app_state_suspended,
                    R.color.surface_container_highest, R.color.on_surface_variant);
            tagIndex++;
        }
        for (int index = tagIndex; index < tags.size(); index++) {
            hideTag(tags.get(index));
        }
    }

    private void bindTag(@NonNull Context context, int tagIndex, @StringRes int label,
                         @ColorRes int containerColor, @ColorRes int onContainerColor) {
        final TextView tag = getOrCreateTag(context, tagIndex);
        tag.setVisibility(View.VISIBLE);
        tag.setLayoutDirection(View.LAYOUT_DIRECTION_LOCALE);
        tag.setText(label);
        tag.setContentDescription(null);
        tag.setEnabled(true);
        tag.setClickable(false);
        tag.setLongClickable(false);
        tag.setFocusable(false);
        ViewCompat.setBackgroundTintList(tag, ColorStateList.valueOf(ContextCompat.getColor(
                context, containerColor)));
        tag.setTextColor(ContextCompat.getColor(context, onContainerColor));
    }

    @NonNull
    private TextView getOrCreateTag(@NonNull Context context, int tagIndex) {
        if (tagIndex < tags.size()) {
            return tags.get(tagIndex);
        }
        final TextView tag = new MaterialTextView(context);
        configureCompactTag(context, tag);
        tags.add(tag);
        advisoryChips.addView(tag);
        return tag;
    }

    private static void configureCompactTag(@NonNull Context context, @NonNull TextView tag) {
        TextViewCompat.setTextAppearance(tag,
                com.google.android.material.R.style.TextAppearance_Material3_LabelSmall);
        tag.setMinHeight(context.getResources().getDimensionPixelSize(
                R.dimen.advisory_tag_min_height));
        final int horizontalPadding = context.getResources().getDimensionPixelSize(
                R.dimen.advisory_tag_horizontal_padding);
        final int verticalPadding = context.getResources().getDimensionPixelSize(
                R.dimen.advisory_tag_vertical_padding);
        tag.setPaddingRelative(horizontalPadding, verticalPadding,
                horizontalPadding, verticalPadding);
        tag.setGravity(Gravity.CENTER_VERTICAL);
        tag.setBackgroundResource(R.drawable.bg_advisory_badge);
        tag.setClickable(false);
        tag.setLongClickable(false);
        tag.setFocusable(false);
        tag.setTextIsSelectable(false);
    }

    private static void hideTag(@NonNull TextView tag) {
        tag.setLayoutDirection(View.LAYOUT_DIRECTION_LOCALE);
        tag.setText(null);
        tag.setContentDescription(null);
        tag.setEnabled(true);
        tag.setClickable(false);
        tag.setLongClickable(false);
        tag.setFocusable(false);
        tag.setVisibility(View.GONE);
    }

    private void bindOpenSettingsAction(@NonNull String currentPackageName) {
        itemView.setOnClickListener(view -> openApplicationDetails(
                view.getContext(), currentPackageName));
        ViewCompat.replaceAccessibilityAction(itemView,
                AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_CLICK,
                itemView.getContext().getString(R.string.app_open_settings),
                (view, arguments) -> {
                    openApplicationDetails(view.getContext(), currentPackageName);
                    return true;
                });
    }

    @StringRes
    private static int getCategoryLabel(@NonNull AppsScanResult.AdvisoryCategory category) {
        switch (category) {
            case ACCESSIBILITY:
                return R.string.app_category_accessibility;
            case DEVICE_ADMIN:
                return R.string.app_category_device_admin;
            case APP_INSTALLATION:
                return R.string.app_category_installation;
            case KEYBOARD:
                return R.string.app_category_keyboard;
            case SENSITIVE_PERMISSIONS:
                return R.string.app_category_permissions;
            case NETWORK:
                return R.string.app_category_network;
            case INSTALL_SOURCE:
                return R.string.app_category_source;
            case COMPATIBILITY:
                return R.string.app_category_compatibility;
            case HIDDEN_APP:
                return R.string.app_category_hidden_app;
            default:
                throw new IllegalArgumentException("Unknown app advisory category: " + category);
        }
    }

    @NonNull
    private static AdvisoryPalette getCategoryPalette(
            @NonNull AppsScanResult.AdvisoryCategory category) {
        switch (category) {
            case ACCESSIBILITY:
                return AdvisoryPalette.INDIGO;
            case DEVICE_ADMIN:
                return AdvisoryPalette.RED;
            case APP_INSTALLATION:
                return AdvisoryPalette.ORANGE;
            case KEYBOARD:
                return AdvisoryPalette.TEAL;
            case SENSITIVE_PERMISSIONS:
                return AdvisoryPalette.ROSE;
            case NETWORK:
                return AdvisoryPalette.BLUE;
            case INSTALL_SOURCE:
                return AdvisoryPalette.AMBER;
            case COMPATIBILITY:
                return AdvisoryPalette.GREEN;
            case HIDDEN_APP:
                return AdvisoryPalette.PURPLE;
            default:
                throw new IllegalArgumentException("Unknown app advisory category: " + category);
        }
    }

    private static void openApplicationDetails(@NonNull Context context,
                                               @NonNull String packageName) {
        final Intent detailsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.fromParts("package", packageName, null));
        try {
            context.startActivity(detailsIntent);
        } catch (ActivityNotFoundException | SecurityException detailsException) {
            openApplicationsSettings(context);
        }
    }

    private static void openApplicationsSettings(@NonNull Context context) {
        try {
            context.startActivity(new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS));
        } catch (ActivityNotFoundException | SecurityException applicationsException) {
            Toast.makeText(context, R.string.app_settings_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    @NonNull
    @Override
    public String toString() {
        return super.toString() + " '" + appName.getText() + " ("
                + packageName.getText() + ")'";
    }
}
