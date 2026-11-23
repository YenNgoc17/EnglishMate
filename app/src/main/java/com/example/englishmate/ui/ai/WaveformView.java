package com.example.englishmate.ui.ai;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class WaveformView extends View {
    private static final float[] BASE = {0.35f, 0.6f, 0.85f, 1f, 0.8f, 0.55f, 0.3f};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private ValueAnimator animator;
    private float phase;
    private boolean active;

    public WaveformView(Context context) {
        this(context, null);
    }

    public WaveformView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setColor(0xCCFFFFFF);
    }

    public void setActive(boolean on) {
        if (active == on) return;
        active = on;
        if (on) {
            animator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2));
            animator.setDuration(900);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new LinearInterpolator());
            animator.addUpdateListener(a -> {
                phase = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        } else {
            if (animator != null) animator.cancel();
            animator = null;
            phase = 0;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int n = BASE.length;
        float w = getWidth(), h = getHeight();
        float barW = w / (n * 2f - 1f);
        for (int i = 0; i < n; i++) {
            float level = active
                    ? 0.25f + 0.75f * BASE[i] * (0.55f + 0.45f * (float) Math.sin(phase + i * 0.9f))
                    : 0.18f + 0.1f * BASE[i];
            float barH = Math.max(barW, h * level);
            float left = i * barW * 2f;
            rect.set(left, (h - barH) / 2f, left + barW, (h + barH) / 2f);
            canvas.drawRoundRect(rect, barW / 2f, barW / 2f, paint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }
}
