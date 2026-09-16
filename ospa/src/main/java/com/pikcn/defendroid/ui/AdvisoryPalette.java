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

import androidx.annotation.ColorRes;

import com.pikcn.defendroid.R;

/**
 * Semantic color families shared by advisory categories.
 *
 * <p>Each family exposes a strong accent plus an accessible container/text pair. Categories
 * should keep the same family in both themes so color remains a useful secondary cue without
 * replacing the category label or icon.</p>
 */
public enum AdvisoryPalette {
    RED(R.color.advisory_red, R.color.advisory_red_container,
            R.color.on_advisory_red_container),
    ORANGE(R.color.advisory_orange, R.color.advisory_orange_container,
            R.color.on_advisory_orange_container),
    AMBER(R.color.advisory_amber, R.color.advisory_amber_container,
            R.color.on_advisory_amber_container),
    GREEN(R.color.advisory_green, R.color.advisory_green_container,
            R.color.on_advisory_green_container),
    TEAL(R.color.advisory_teal, R.color.advisory_teal_container,
            R.color.on_advisory_teal_container),
    BLUE(R.color.advisory_blue, R.color.advisory_blue_container,
            R.color.on_advisory_blue_container),
    INDIGO(R.color.advisory_indigo, R.color.advisory_indigo_container,
            R.color.on_advisory_indigo_container),
    PURPLE(R.color.advisory_purple, R.color.advisory_purple_container,
            R.color.on_advisory_purple_container),
    ROSE(R.color.advisory_rose, R.color.advisory_rose_container,
            R.color.on_advisory_rose_container);

    @ColorRes
    private final int accentColorRes;
    @ColorRes
    private final int containerColorRes;
    @ColorRes
    private final int onContainerColorRes;

    AdvisoryPalette(@ColorRes int accentColorRes, @ColorRes int containerColorRes,
                    @ColorRes int onContainerColorRes) {
        this.accentColorRes = accentColorRes;
        this.containerColorRes = containerColorRes;
        this.onContainerColorRes = onContainerColorRes;
    }

    @ColorRes
    public int getAccentColorRes() {
        return accentColorRes;
    }

    @ColorRes
    public int getContainerColorRes() {
        return containerColorRes;
    }

    @ColorRes
    public int getOnContainerColorRes() {
        return onContainerColorRes;
    }
}
