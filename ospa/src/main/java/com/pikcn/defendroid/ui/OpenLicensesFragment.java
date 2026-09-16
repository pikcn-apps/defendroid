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
