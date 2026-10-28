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

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.pikcn.defendroid.app.ScanWorker;

public final class ScanViewModel extends ViewModel {
    private final MutableLiveData<Integer> scanState = new MutableLiveData<>();
    private boolean scanInProgress;
    private boolean terminalStatePending;

    @NonNull
    public LiveData<Integer> getScanState() {
        return scanState;
    }

    void prepareForScreen() {
        if (!scanInProgress && !terminalStatePending) {
            // Reset only after the previous terminal state has been consumed. Configuration
            // recreation must keep an unconsumed result available to the replacement view.
            scanState.setValue(null);
        }
    }

    void startScan(@NonNull final Context context) {
        if (scanInProgress) {
            return;
        }

        final ScanWorker worker = new ScanWorker(context, this::onScanStateChanged);
        scanInProgress = true;
        terminalStatePending = false;
        scanState.setValue(ScanWorker.STATE_ENQUEUED);

        // A scan is one finite task, so it does not need a reusable, closeable executor.
        final Thread scanThread = new Thread(worker, "Defendroid scan");
        scanThread.start();
    }

    private void onScanStateChanged(final int state) {
        if (state == ScanWorker.STATE_SUCCEEDED || state == ScanWorker.STATE_FAILED) {
            scanInProgress = false;
            terminalStatePending = true;
        }
        scanState.setValue(state);
    }

    public void consumeTerminalState(final int state) {
        final Integer currentState = scanState.getValue();
        if (terminalStatePending && currentState != null && currentState == state
                && (state == ScanWorker.STATE_SUCCEEDED || state == ScanWorker.STATE_FAILED)) {
            terminalStatePending = false;
        }
    }
}
