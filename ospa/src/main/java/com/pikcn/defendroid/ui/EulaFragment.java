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

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.pikcn.defendroid.databinding.FragmentEulaBinding;

public class EulaFragment extends Fragment {
    private FragmentEulaBinding binding;
    private EulaAcceptanceViewModel acceptanceViewModel;

    @NonNull
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEulaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        acceptanceViewModel = new ViewModelProvider(requireActivity())
                .get(EulaAcceptanceViewModel.class);
        acceptanceViewModel.getAcceptanceResult().observe(
                getViewLifecycleOwner(), this::finishAcceptance);

        binding.buttonAcceptEula.setOnClickListener(buttonView -> {
            buttonView.setEnabled(false);
            acceptanceViewModel.beginAcceptance();
            final Context applicationContext =
                    buttonView.getContext().getApplicationContext();
            final Thread preferenceThread = new Thread(() -> {
                final boolean saved = MainActivity.EulaAcceptanceStore.accept(
                        applicationContext);
                acceptanceViewModel.finishAcceptance(saved);
            }, "Defendroid EULA write");
            preferenceThread.start();
        });
    }

    private void finishAcceptance(@Nullable final Boolean saved) {
        if (Boolean.TRUE.equals(saved)) {
            if (getActivity() instanceof MainActivity activity) {
                activity.onEulaAccepted();
            }
            return;
        }

        final FragmentEulaBinding currentBinding = binding;
        if (currentBinding == null) {
            return;
        }
        currentBinding.buttonAcceptEula.setEnabled(saved != null);
    }

    public static final class EulaAcceptanceViewModel extends ViewModel {
        private final MutableLiveData<Boolean> acceptanceResult = new MutableLiveData<>();

        @NonNull
        LiveData<Boolean> getAcceptanceResult() {
            return acceptanceResult;
        }

        void beginAcceptance() {
            acceptanceResult.setValue(null);
        }

        void finishAcceptance(final boolean saved) {
            acceptanceResult.postValue(saved);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
