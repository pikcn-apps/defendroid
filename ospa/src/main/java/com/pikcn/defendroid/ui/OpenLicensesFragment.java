package com.pikcn.defendroid.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.WebView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pikcn.defendroid.databinding.FragmentOpenLicensesBinding;

public class OpenLicensesFragment extends Fragment {
    private FragmentOpenLicensesBinding binding;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOpenLicensesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.licenceView.setBackgroundColor(Color.TRANSPARENT);
        binding.licenceView.clearHistory();
        binding.licenceView.loadUrl("file:///android_asset/dependency-license.html");
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            final WebView licenceView = binding.licenceView;
            licenceView.stopLoading();
            licenceView.clearHistory();
            final ViewParent parent = licenceView.getParent();
            if (parent instanceof ViewGroup parentView) {
                parentView.removeView(licenceView);
            }
            licenceView.destroy();
            binding = null;
        }
        super.onDestroyView();
    }
}
