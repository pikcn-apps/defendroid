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

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;

import com.pikcn.defendroid.R;
import com.pikcn.defendroid.app.ScanWorker;
import com.pikcn.defendroid.databinding.FragmentScanBinding;

public class ScanFragment extends Fragment {
    private FragmentScanBinding binding;
    @Nullable
    private Runnable pendingResultsNavigation;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentScanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final FragmentScanBinding viewBinding = binding;
        if (viewBinding == null) {
            throw new IllegalStateException("Scan view binding is unavailable");
        }
        final Context applicationContext = requireContext().getApplicationContext();

        final ScanViewModel scanViewModel = new ViewModelProvider(requireActivity())
                .get(ScanViewModel.class);
        scanViewModel.prepareForScreen();
        renderScanState(scanViewModel, scanViewModel.getScanState().getValue());
        scanViewModel.getScanState().observe(getViewLifecycleOwner(), state ->
                renderScanState(scanViewModel, state));
        final LifecycleEventObserver resumeObserver = (source, event) -> {
            if (event == Lifecycle.Event.ON_RESUME) {
                renderScanState(scanViewModel, scanViewModel.getScanState().getValue());
            }
        };
        getViewLifecycleOwner().getLifecycle().addObserver(resumeObserver);

        viewBinding.btnScan.setOnClickListener(buttonView -> {
            buttonView.setEnabled(false);
            scanViewModel.startScan(applicationContext);
        });
    }

    private void renderScanState(@NonNull final ScanViewModel scanViewModel,
                                 @Nullable final Integer state) {
        final FragmentScanBinding currentBinding = binding;
        if (currentBinding == null) {
            return;
        }

        if (state == null) {
            cancelPendingResultsNavigation();
            currentBinding.btnScan.setEnabled(true);
            currentBinding.btnScan.setText(R.string.scan_button);
            setStatusText(currentBinding, R.string.start_scan);
            currentBinding.privacyOrbit.showIdle();
            return;
        }

        switch (state) {
            case ScanWorker.STATE_ENQUEUED:
            case ScanWorker.STATE_RUNNING:
                cancelPendingResultsNavigation();
                currentBinding.btnScan.setEnabled(false);
                currentBinding.btnScan.setText(R.string.scan_button);
                setStatusText(currentBinding, R.string.scanning);
                currentBinding.privacyOrbit.startScanning();
                break;
            case ScanWorker.STATE_SUCCEEDED:
                currentBinding.btnScan.setEnabled(false);
                currentBinding.btnScan.setText(R.string.scan_button);
                setStatusText(currentBinding, R.string.scan_complete);
                currentBinding.privacyOrbit.showComplete();
                scheduleResultsNavigation(scanViewModel, currentBinding);
                break;
            case ScanWorker.STATE_FAILED:
            default:
                cancelPendingResultsNavigation();
                currentBinding.btnScan.setEnabled(true);
                currentBinding.btnScan.setText(R.string.scan_try_again);
                setStatusText(currentBinding, R.string.error_during_scan);
                currentBinding.privacyOrbit.showIdle();
                break;
        }
    }

    private void scheduleResultsNavigation(@NonNull final ScanViewModel scanViewModel,
                                           @NonNull final FragmentScanBinding viewBinding) {
        if (pendingResultsNavigation != null
                || !getViewLifecycleOwner().getLifecycle().getCurrentState()
                .isAtLeast(Lifecycle.State.RESUMED)) {
            return;
        }

        pendingResultsNavigation = () -> {
            pendingResultsNavigation = null;
            if (binding != viewBinding
                    || !getViewLifecycleOwner().getLifecycle().getCurrentState()
                    .isAtLeast(Lifecycle.State.RESUMED)
                    || getParentFragmentManager().isStateSaved()) {
                return;
            }

            final NavController controller = NavHostFragment.findNavController(this);
            final NavDestination destination = controller.getCurrentDestination();
            if (destination != null && destination.getId() == R.id.nav_scan) {
                controller.navigate(R.id.action_scan_to_apps);
                scanViewModel.consumeTerminalState(ScanWorker.STATE_SUCCEEDED);
            }
        };
        final long delay = ValueAnimator.areAnimatorsEnabled()
                ? PrivacyOrbitView.getRecommendedCompletionHoldMillis()
                : 0L;
        viewBinding.getRoot().postDelayed(pendingResultsNavigation, delay);
    }

    private void setStatusText(@NonNull final FragmentScanBinding viewBinding,
                               @StringRes final int textResource) {
        final CharSequence nextText = getText(textResource);
        if (!TextUtils.equals(viewBinding.textScan.getText(), nextText)) {
            viewBinding.textScan.setText(nextText);
        }
    }

    private void cancelPendingResultsNavigation() {
        final Runnable callback = pendingResultsNavigation;
        final FragmentScanBinding currentBinding = binding;
        if (callback != null && currentBinding != null) {
            currentBinding.getRoot().removeCallbacks(callback);
        }
        pendingResultsNavigation = null;
    }

    @Override
    public void onDestroyView() {
        cancelPendingResultsNavigation();
        if (binding != null) {
            binding.btnScan.setOnClickListener(null);
        }
        super.onDestroyView();
        binding = null;
    }
}
