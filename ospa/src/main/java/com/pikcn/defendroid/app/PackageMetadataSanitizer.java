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

package com.pikcn.defendroid.app;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

final class PackageMetadataSanitizer {
    private static final int MAX_DISPLAY_CODE_POINTS = 160;

    private PackageMetadataSanitizer() {
        throw new UnsupportedOperationException();
    }

    @NonNull
    static String sanitizeLabel(@Nullable final CharSequence value,
                                @NonNull final String fallback) {
        if (value == null) {
            return fallback;
        }

        final String source = value.toString();
        final StringBuilder sanitized = new StringBuilder(
                Math.min(source.length(), MAX_DISPLAY_CODE_POINTS));
        boolean pendingSpace = false;
        boolean truncated = false;
        int displayedCodePoints = 0;

        for (int offset = 0; offset < source.length();) {
            final int codePoint = source.codePointAt(offset);
            offset += Character.charCount(codePoint);

            if (Character.isWhitespace(codePoint)) {
                pendingSpace = !TextUtils.isEmpty(sanitized);
                continue;
            }
            if (Character.isISOControl(codePoint) || isDirectionalControl(codePoint)) {
                continue;
            }
            if (displayedCodePoints == MAX_DISPLAY_CODE_POINTS) {
                truncated = true;
                break;
            }
            if (pendingSpace) {
                sanitized.append(' ');
                pendingSpace = false;
            }
            sanitized.appendCodePoint(codePoint);
            displayedCodePoints++;
        }

        if (TextUtils.isEmpty(sanitized)) {
            return fallback;
        }
        if (truncated) {
            sanitized.append('…');
        }
        return sanitized.toString();
    }

    private static boolean isDirectionalControl(final int codePoint) {
        return codePoint == 0x061c
                || codePoint == 0x200e
                || codePoint == 0x200f
                || (codePoint >= 0x202a && codePoint <= 0x202e)
                || (codePoint >= 0x2066 && codePoint <= 0x2069);
    }
}
