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
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.pikcn.defendroid.R;

/**
 * A lightweight, decorative visualization for the private on-device scan.
 *
 * <p>The surrounding screen owns all status text and accessibility announcements. This view is
 * deliberately excluded from the accessibility tree so the scan state is announced only once.</p>
 */
public final class PrivacyOrbitView extends View {
    private static final int OUTER_SEGMENT_COUNT = 12;
    private static final int INNER_ARC_COUNT = 3;

    private static final float FULL_ROTATION_DEGREES = 360.0f;
    private static final float OUTER_SEGMENT_STEP_DEGREES = 30.0f;
    private static final float OUTER_SEGMENT_SWEEP_DEGREES = 18.0f;
    private static final float MIDDLE_ARC_SWEEP_DEGREES = 124.0f;
    private static final float INNER_ARC_STEP_DEGREES = 120.0f;
    private static final float INNER_ARC_SWEEP_DEGREES = 58.0f;

    // These rotations reproduce the selected Privacy Orbit prototype over one scan cycle.
    private static final float OUTER_ROTATION_PER_CYCLE = 270.0f;
    private static final float MIDDLE_ROTATION_PER_CYCLE = -340.0f;
    private static final float INNER_ROTATION_PER_CYCLE = 430.0f;
    private static final long SCAN_CYCLE_DURATION_MILLIS = 1_080L;
    private static final long RECOMMENDED_COMPLETION_HOLD_MILLIS = 420L;

    private static final int STATE_IDLE = 0;
    private static final int STATE_SCANNING = 1;
    private static final int STATE_COMPLETE = 2;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint middlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloOutlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint symbolPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path symbolPath = new Path();
    private final RectF outerBounds = new RectF();
    private final RectF middleBounds = new RectF();
    private final RectF innerBounds = new RectF();
    private final ValueAnimator animator;

    private float centerX;
    private float centerY;
    private float innerRadius;
    private float coreRadius;
    private float innerDotRadius;
    private float outerRotation = -90.0f;
    private float middleRotation = -34.0f;
    private float innerRotation = 18.0f;
    private float previousAnimationFraction;
    private boolean hasPreviousAnimationFraction;
    private boolean animationRequested;
    private int displayState = STATE_IDLE;

    public PrivacyOrbitView(@NonNull final Context context) {
        this(context, null);
    }

    public PrivacyOrbitView(@NonNull final Context context,
                            @Nullable final AttributeSet attributes) {
        this(context, attributes, 0);
    }

    public PrivacyOrbitView(@NonNull final Context context,
                            @Nullable final AttributeSet attributes,
                            final int defaultStyleAttribute) {
        super(context, attributes, defaultStyleAttribute);
        configurePaints(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_NONE);
        setClickable(false);
        setFocusable(false);

        animator = ValueAnimator.ofFloat(0.0f, 1.0f);
        animator.setDuration(SCAN_CYCLE_DURATION_MILLIS);
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.RESTART);
        animator.addUpdateListener(animation -> advanceRotation(animation.getAnimatedFraction()));
    }

    /** Restores the calm, ready-to-scan composition. */
    public void showIdle() {
        displayState = STATE_IDLE;
        animationRequested = false;
        stopAnimator();
        outerRotation = -90.0f;
        middleRotation = -34.0f;
        innerRotation = 18.0f;
        invalidate();
    }

    /** Starts the alternating Privacy Orbit motion when system animations are enabled. */
    public void startScanning() {
        displayState = STATE_SCANNING;
        animationRequested = true;
        updateAnimatorState();
        invalidate();
    }

    /** Keeps the orbit moving while replacing the search mark with a completion check. */
    public void showComplete() {
        displayState = STATE_COMPLETE;
        animationRequested = true;
        updateAnimatorState();
        invalidate();
    }

    /**
     * Suggested time for the completed check mark to remain visible before navigating away.
     * Accessibility announcements remain the responsibility of the containing screen.
     */
    public static long getRecommendedCompletionHoldMillis() {
        return RECOMMENDED_COMPLETION_HOLD_MILLIS;
    }

    @Override
    protected void onMeasure(final int widthMeasureSpec, final int heightMeasureSpec) {
        final int desiredOrbitSize = Math.round(240.0f * getResources().getDisplayMetrics().density);
        final int desiredWidth = Math.max(getSuggestedMinimumWidth(),
                desiredOrbitSize + getPaddingLeft() + getPaddingRight());
        final int desiredHeight = Math.max(getSuggestedMinimumHeight(),
                desiredOrbitSize + getPaddingTop() + getPaddingBottom());
        setMeasuredDimension(resolveSize(desiredWidth, widthMeasureSpec),
                resolveSize(desiredHeight, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(final int width, final int height,
                                 final int oldWidth, final int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        final float contentWidth = Math.max(0.0f,
                width - getPaddingLeft() - getPaddingRight());
        final float contentHeight = Math.max(0.0f,
                height - getPaddingTop() - getPaddingBottom());
        final float orbitSize = Math.min(contentWidth, contentHeight);
        final float unit = orbitSize / 280.0f;

        centerX = getPaddingLeft() + contentWidth * 0.5f;
        centerY = getPaddingTop() + contentHeight * 0.5f;
        final float outerRadius = orbitSize * (118.0f / 280.0f);
        final float middleRadius = orbitSize * (88.0f / 280.0f);
        innerRadius = orbitSize * (58.0f / 280.0f);
        coreRadius = orbitSize * (37.0f / 280.0f);
        innerDotRadius = Math.max(dpToPixels(2.5f), 4.5f * unit);

        outerBounds.set(centerX - outerRadius, centerY - outerRadius,
                centerX + outerRadius, centerY + outerRadius);
        middleBounds.set(centerX - middleRadius, centerY - middleRadius,
                centerX + middleRadius, centerY + middleRadius);
        innerBounds.set(centerX - innerRadius, centerY - innerRadius,
                centerX + innerRadius, centerY + innerRadius);

        trackPaint.setStrokeWidth(Math.max(dpToPixels(1.0f), 1.4f * unit));
        outerPaint.setStrokeWidth(Math.max(dpToPixels(4.0f), 8.0f * unit));
        middlePaint.setStrokeWidth(Math.max(dpToPixels(2.0f), 4.0f * unit));
        innerPaint.setStrokeWidth(Math.max(dpToPixels(2.0f), 4.0f * unit));
        haloOutlinePaint.setStrokeWidth(Math.max(dpToPixels(0.75f), unit));
        symbolPaint.setStrokeWidth(Math.max(dpToPixels(2.5f), 4.5f * unit));
    }

    @Override
    protected void onDraw(@NonNull final android.graphics.Canvas canvas) {
        super.onDraw(canvas);
        if (outerBounds.isEmpty()) {
            return;
        }

        canvas.drawOval(outerBounds, trackPaint);
        drawOuterSegments(canvas);
        drawMiddleArcs(canvas);
        drawInnerArcsAndDots(canvas);
        canvas.drawCircle(centerX, centerY, coreRadius, haloPaint);
        canvas.drawCircle(centerX, centerY, coreRadius, haloOutlinePaint);

        if (displayState == STATE_COMPLETE) {
            drawCheckMark(canvas);
        } else {
            drawShieldAndSearch(canvas);
        }
    }

    private void drawOuterSegments(@NonNull final android.graphics.Canvas canvas) {
        for (int segment = 0; segment < OUTER_SEGMENT_COUNT; segment++) {
            final float startAngle = outerRotation + segment * OUTER_SEGMENT_STEP_DEGREES;
            canvas.drawArc(outerBounds, startAngle, OUTER_SEGMENT_SWEEP_DEGREES,
                    false, outerPaint);
        }
    }

    private void drawMiddleArcs(@NonNull final android.graphics.Canvas canvas) {
        canvas.drawArc(middleBounds, middleRotation, MIDDLE_ARC_SWEEP_DEGREES,
                false, middlePaint);
        canvas.drawArc(middleBounds, middleRotation + 180.0f, MIDDLE_ARC_SWEEP_DEGREES,
                false, middlePaint);
    }

    private void drawInnerArcsAndDots(@NonNull final android.graphics.Canvas canvas) {
        for (int arc = 0; arc < INNER_ARC_COUNT; arc++) {
            final float startAngle = innerRotation + arc * INNER_ARC_STEP_DEGREES;
            canvas.drawArc(innerBounds, startAngle, INNER_ARC_SWEEP_DEGREES,
                    false, innerPaint);

            final double endAngleRadians = Math.toRadians(startAngle + INNER_ARC_SWEEP_DEGREES);
            final float dotX = centerX + innerRadius * (float) Math.cos(endAngleRadians);
            final float dotY = centerY + innerRadius * (float) Math.sin(endAngleRadians);
            canvas.drawCircle(dotX, dotY, innerDotRadius, innerDotPaint);
        }
    }

    private void drawShieldAndSearch(@NonNull final android.graphics.Canvas canvas) {
        symbolPaint.setStyle(Paint.Style.STROKE);
        symbolPaint.setStrokeJoin(Paint.Join.ROUND);
        symbolPaint.setStrokeCap(Paint.Cap.ROUND);

        symbolPath.reset();
        symbolPath.moveTo(centerX, centerY - coreRadius * 0.73f);
        symbolPath.lineTo(centerX + coreRadius * 0.54f, centerY - coreRadius * 0.50f);
        symbolPath.lineTo(centerX + coreRadius * 0.54f, centerY - coreRadius * 0.03f);
        symbolPath.cubicTo(centerX + coreRadius * 0.54f, centerY + coreRadius * 0.40f,
                centerX + coreRadius * 0.28f, centerY + coreRadius * 0.68f,
                centerX, centerY + coreRadius * 0.84f);
        symbolPath.cubicTo(centerX - coreRadius * 0.28f, centerY + coreRadius * 0.68f,
                centerX - coreRadius * 0.54f, centerY + coreRadius * 0.40f,
                centerX - coreRadius * 0.54f, centerY - coreRadius * 0.03f);
        symbolPath.lineTo(centerX - coreRadius * 0.54f, centerY - coreRadius * 0.50f);
        symbolPath.close();
        canvas.drawPath(symbolPath, symbolPaint);

        final float lensCenterX = centerX + coreRadius * 0.30f;
        final float lensCenterY = centerY + coreRadius * 0.19f;
        final float lensRadius = coreRadius * 0.21f;
        canvas.drawCircle(lensCenterX, lensCenterY, lensRadius, symbolPaint);
        canvas.drawLine(lensCenterX + lensRadius * 0.72f,
                lensCenterY + lensRadius * 0.72f,
                centerX + coreRadius * 0.63f,
                centerY + coreRadius * 0.56f,
                symbolPaint);
    }

    private void drawCheckMark(@NonNull final android.graphics.Canvas canvas) {
        symbolPaint.setStyle(Paint.Style.STROKE);
        symbolPaint.setStrokeJoin(Paint.Join.ROUND);
        symbolPaint.setStrokeCap(Paint.Cap.ROUND);
        symbolPath.reset();
        symbolPath.moveTo(centerX - coreRadius * 0.36f, centerY + coreRadius * 0.02f);
        symbolPath.lineTo(centerX - coreRadius * 0.10f, centerY + coreRadius * 0.28f);
        symbolPath.lineTo(centerX + coreRadius * 0.43f, centerY - coreRadius * 0.34f);
        canvas.drawPath(symbolPath, symbolPaint);
    }

    private void advanceRotation(final float animationFraction) {
        if (!hasPreviousAnimationFraction) {
            previousAnimationFraction = animationFraction;
            hasPreviousAnimationFraction = true;
            return;
        }

        float fractionDelta = animationFraction - previousAnimationFraction;
        if (fractionDelta < 0.0f) {
            fractionDelta += 1.0f;
        }
        previousAnimationFraction = animationFraction;

        outerRotation = normalizeDegrees(
                outerRotation + fractionDelta * OUTER_ROTATION_PER_CYCLE);
        middleRotation = normalizeDegrees(
                middleRotation + fractionDelta * MIDDLE_ROTATION_PER_CYCLE);
        innerRotation = normalizeDegrees(
                innerRotation + fractionDelta * INNER_ROTATION_PER_CYCLE);
        invalidate();
    }

    private void updateAnimatorState() {
        if (animator == null) {
            return;
        }
        final boolean shouldRun = animationRequested
                && isAttachedToWindow()
                && getWindowVisibility() == VISIBLE
                && isShown()
                && ValueAnimator.areAnimatorsEnabled();
        if (shouldRun) {
            if (!animator.isStarted()) {
                hasPreviousAnimationFraction = false;
                animator.start();
            }
        } else {
            stopAnimator();
        }
    }

    private void stopAnimator() {
        if (animator != null && animator.isStarted()) {
            animator.cancel();
        }
        hasPreviousAnimationFraction = false;
    }

    private void configurePaints(@NonNull final Context context) {
        configureStrokePaint(trackPaint, ContextCompat.getColor(context, R.color.outline_variant),
                150);
        configureStrokePaint(outerPaint, ContextCompat.getColor(context, R.color.brand_primary),
                215);
        configureStrokePaint(middlePaint, ContextCompat.getColor(context, R.color.brand_secondary),
                230);
        configureStrokePaint(innerPaint, ContextCompat.getColor(context, R.color.success), 255);
        innerDotPaint.setStyle(Paint.Style.FILL);
        innerDotPaint.setColor(ContextCompat.getColor(context, R.color.success));

        haloPaint.setStyle(Paint.Style.FILL);
        haloPaint.setColor(ContextCompat.getColor(context, R.color.brand_primary_container));
        haloPaint.setAlpha(185);
        configureStrokePaint(haloOutlinePaint,
                ContextCompat.getColor(context, R.color.outline_variant), 150);

        symbolPaint.setColor(ContextCompat.getColor(context, R.color.brand_primary));
        symbolPaint.setStyle(Paint.Style.STROKE);
    }

    private static void configureStrokePaint(@NonNull final Paint paint,
                                             @ColorInt final int color,
                                             final int alpha) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(color);
        paint.setAlpha(alpha);
    }

    private float dpToPixels(final float densityIndependentPixels) {
        return densityIndependentPixels * getResources().getDisplayMetrics().density;
    }

    private static float normalizeDegrees(final float degrees) {
        final float normalized = degrees % FULL_ROTATION_DEGREES;
        return normalized < 0.0f ? normalized + FULL_ROTATION_DEGREES : normalized;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateAnimatorState();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopAnimator();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(@NonNull final View changedView, final int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        updateAnimatorState();
    }

    @Override
    protected void onWindowVisibilityChanged(final int visibility) {
        super.onWindowVisibilityChanged(visibility);
        updateAnimatorState();
    }

    @Override
    public void onVisibilityAggregated(final boolean isVisible) {
        super.onVisibilityAggregated(isVisible);
        updateAnimatorState();
    }
}
