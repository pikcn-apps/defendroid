package com.pikcn.defendroid.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.pikcn.defendroid.R;
import com.pikcn.defendroid.app.ScanWorker;
import com.pikcn.defendroid.databinding.FragmentScanBinding;

public class ScanFragment extends Fragment {
    private FragmentScanBinding binding;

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

        // Initial screen: only the scan button is visible.
        viewBinding.progressScan.setVisibility(View.INVISIBLE);
        viewBinding.textScan.setVisibility(View.INVISIBLE);
        final ScanViewModel scanViewModel = new ViewModelProvider(this).get(ScanViewModel.class);
        scanViewModel.getScanState().observe(getViewLifecycleOwner(), this::renderScanState);
        final LifecycleEventObserver resumeObserver = (source, event) -> {
            if (event == Lifecycle.Event.ON_RESUME) {
                renderScanState(scanViewModel.getScanState().getValue());
            }
        };
        getViewLifecycleOwner().getLifecycle().addObserver(resumeObserver);

        viewBinding.btnScan.setOnClickListener(buttonView -> {
            buttonView.setEnabled(false);
            scanViewModel.startScan(applicationContext);
        });
    }

    private void renderScanState(@Nullable final Integer state) {
        final FragmentScanBinding currentBinding = binding;
        if (currentBinding == null || state == null) {
            return;
        }

        currentBinding.textScan.setVisibility(View.VISIBLE);
        switch (state) {
            case ScanWorker.STATE_ENQUEUED:
                currentBinding.btnScan.setEnabled(false);
                currentBinding.textScan.setText(R.string.initiating_scan);
                currentBinding.progressScan.setVisibility(View.VISIBLE);
                currentBinding.progressScan.setIndeterminate(true);
                currentBinding.progressScan.setIndicatorDirection(
                        LinearProgressIndicator.INDICATOR_DIRECTION_END_TO_START);
                break;
            case ScanWorker.STATE_RUNNING:
                currentBinding.btnScan.setEnabled(false);
                currentBinding.textScan.setText(R.string.scanning);
                currentBinding.progressScan.setVisibility(View.VISIBLE);
                currentBinding.progressScan.setIndeterminate(true);
                currentBinding.progressScan.setIndicatorDirection(
                        LinearProgressIndicator.INDICATOR_DIRECTION_START_TO_END);
                break;
            case ScanWorker.STATE_SUCCEEDED:
                currentBinding.btnScan.setEnabled(false);
                currentBinding.textScan.setText(R.string.scan_complete);
                currentBinding.progressScan.setVisibility(View.INVISIBLE);
                if (getViewLifecycleOwner().getLifecycle().getCurrentState()
                        .isAtLeast(Lifecycle.State.RESUMED)
                        && !getParentFragmentManager().isStateSaved()) {
                    final NavController controller = NavHostFragment.findNavController(this);
                    final NavDestination destination = controller.getCurrentDestination();
                    if (destination != null && destination.getId() == R.id.nav_scan) {
                        controller.navigate(R.id.action_scan_to_apps);
                    }
                }
                break;
            case ScanWorker.STATE_FAILED:
            default:
                currentBinding.btnScan.setEnabled(true);
                currentBinding.textScan.setText(R.string.error_during_scan);
                currentBinding.progressScan.setVisibility(View.INVISIBLE);
                currentBinding.progressScan.setIndeterminate(false);
                break;
        }
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.btnScan.setOnClickListener(null);
        }
        super.onDestroyView();
        binding = null;
    }
}
