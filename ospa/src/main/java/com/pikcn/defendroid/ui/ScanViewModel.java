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

    @NonNull
    LiveData<Integer> getScanState() {
        return scanState;
    }

    void startScan(@NonNull final Context context) {
        if (scanInProgress) {
            return;
        }

        scanInProgress = true;
        scanState.setValue(ScanWorker.STATE_ENQUEUED);

        // A scan is one finite task, so it does not need a reusable, closeable executor.
        final Thread scanThread = new Thread(
                new ScanWorker(context, this::onScanStateChanged), "Defendroid scan");
        scanThread.start();
    }

    private void onScanStateChanged(final int state) {
        if (state == ScanWorker.STATE_SUCCEEDED || state == ScanWorker.STATE_FAILED) {
            scanInProgress = false;
        }
        scanState.setValue(state);
    }
}
