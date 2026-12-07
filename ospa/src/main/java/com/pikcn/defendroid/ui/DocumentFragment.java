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

import com.pikcn.defendroid.databinding.FragmentDocumentBinding;

/**
 * Shows an HTML document bundled in the assets folder: the open-source licenses by default, or
 * the asset named by the {@code asset} navigation argument.
 */
public class DocumentFragment extends Fragment {
    private static final String ARG_ASSET = "asset";
    private static final String LICENSES_ASSET = "open-source-licenses.html";

    private FragmentDocumentBinding binding;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocumentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final Bundle arguments = getArguments();
        final String asset = arguments == null
                ? LICENSES_ASSET
                : arguments.getString(ARG_ASSET, LICENSES_ASSET);
        binding.licensesIntroCard.setVisibility(
                LICENSES_ASSET.equals(asset) ? View.VISIBLE : View.GONE);
        binding.documentView.setBackgroundColor(Color.TRANSPARENT);
        binding.documentView.clearHistory();
        binding.documentView.loadUrl("file:///android_asset/" + asset);
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            final WebView documentView = binding.documentView;
            documentView.stopLoading();
            documentView.clearHistory();
            final ViewParent parent = documentView.getParent();
            if (parent instanceof ViewGroup parentView) {
                parentView.removeView(documentView);
            }
            documentView.destroy();
            binding = null;
        }
        super.onDestroyView();
    }
}
