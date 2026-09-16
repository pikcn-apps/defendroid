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

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pikcn.defendroid.R;
import com.pikcn.defendroid.app.ScanWorker;
import com.pikcn.defendroid.app.SettingsScanResult;
import com.pikcn.defendroid.databinding.FragmentSettingsAdvisoryListBinding;
import com.pikcn.defendroid.ui.AdvisoryEmptyStateRecyclerViewAdapter;
import com.pikcn.defendroid.ui.AdvisorySummaryRecyclerViewAdapter;
import com.pikcn.defendroid.ui.ScanViewModel;

import java.util.List;

public class SettingsAdvisoryFragment extends Fragment {
    @Nullable
    private FragmentSettingsAdvisoryListBinding binding;

    @NonNull
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater, @Nullable final ViewGroup container,
                             @Nullable final Bundle savedInstanceState) {
        binding = FragmentSettingsAdvisoryListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull final View view,
                              @Nullable final Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final FragmentSettingsAdvisoryListBinding currentBinding = binding;
        if (currentBinding == null) {
            throw new IllegalStateException("Settings advisory view binding is unavailable");
        }

        currentBinding.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        refreshAdvisories();

        final ScanViewModel scanViewModel = new ViewModelProvider(requireActivity())
                .get(ScanViewModel.class);
        scanViewModel.getScanState().observe(getViewLifecycleOwner(), state -> {
            if (state != null && state == ScanWorker.STATE_SUCCEEDED) {
                refreshAdvisories();
                scanViewModel.consumeTerminalState(ScanWorker.STATE_SUCCEEDED);
            }
        });
    }

    private void refreshAdvisories() {
        final FragmentSettingsAdvisoryListBinding currentBinding = binding;
        if (currentBinding == null) {
            return;
        }

        final List<SettingsScanResult> results = ScanWorker.getSettingsScanResults();
        final int resultCount = results.size();
        final boolean hasResults = resultCount > 0;
        final boolean hasCompletedScan = ScanWorker.hasCompletedScan();
        final int emptyTitleResource = hasCompletedScan
                ? R.string.settings_empty_title
                : R.string.no_scan_title;
        final int emptyDescriptionResource = hasCompletedScan
                ? R.string.settings_empty_description
                : R.string.no_scan_description;

        final RecyclerView recyclerView = currentBinding.list;
        recyclerView.setAdapter(new ConcatAdapter(
                new AdvisorySummaryRecyclerViewAdapter(
                        R.drawable.ic_device_settings,
                        getText(R.string.menu_settings_advisory),
                        getResources().getQuantityString(
                                R.plurals.settings_advisory_count, resultCount, resultCount),
                        getText(R.string.settings_summary_description)),
                new SettingsAdvisoryRecyclerViewAdapter(results),
                new AdvisoryEmptyStateRecyclerViewAdapter(
                        !hasResults,
                        getText(emptyTitleResource),
                        getText(emptyDescriptionResource))));
    }

    @Override
    public void onDestroyView() {
        final FragmentSettingsAdvisoryListBinding currentBinding = binding;
        if (currentBinding != null) {
            currentBinding.list.setAdapter(null);
        }
        super.onDestroyView();
        binding = null;
    }
}
