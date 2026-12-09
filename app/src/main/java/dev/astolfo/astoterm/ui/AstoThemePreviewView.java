package dev.astolfo.astoterm.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import dev.astolfo.astoterm.theme.AstoTheme;

/** Small preview of a theme: background, foreground sample and the 16 ANSI colors. */
public final class AstoThemePreviewView extends View {

    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mRect = new RectF();
    @Nullable private AstoTheme mTheme;

    public AstoThemePreviewView(Context context) {
        super(context);
    }

    public AstoThemePreviewView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public AstoThemePreviewView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setTheme(@Nullable AstoTheme theme) {
        mTheme = theme;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (mTheme == null) return;

        float radius = dp(6);
        mRect.set(0, 0, getWidth(), getHeight());
        mPaint.setColor(mTheme.background);
        canvas.drawRoundRect(mRect, radius, radius, mPaint);

        float padding = dp(6);
        float swatch = (getWidth() - padding * 2) / 8f;
        float top = getHeight() - padding - swatch * 2;

        for (int i = 0; i < 16; i++) {
            int row = i / 8;
            int col = i % 8;
            mPaint.setColor(mTheme.ansi[i]);
            canvas.drawRect(padding + col * swatch, top + row * swatch,
                padding + (col + 1) * swatch - dp(1), top + (row + 1) * swatch - dp(1), mPaint);
        }

        mPaint.setColor(mTheme.foreground);
        mPaint.setTextSize(dp(13));
        mPaint.setTypeface(android.graphics.Typeface.MONOSPACE);
        canvas.drawText("Aa", padding, padding + dp(12), mPaint);

        mPaint.setColor(mTheme.cursor);
        canvas.drawRect(padding + dp(26), padding, padding + dp(28), padding + dp(12), mPaint);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
