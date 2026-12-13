package org.telegram.ui.mymod;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

import org.telegram.messenger.AndroidUtilities;

/**
 * The decorative pattern of the profile header: stars, an aurora of soft bands, or a
 * thin geometric grid. The style and colour are chosen in the settings.
 */
public class MyModPatterns {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path path = new Path();

    private MyModPatterns() {
    }

    private static float rnd(int index, int salt) {
        double v = Math.sin(index * 12.9898 + salt * 78.233) * 43758.5453;
        return (float) (v - Math.floor(v));
    }

    public static void draw(Canvas canvas, int width, int height, int salt) {
        final int style = MyModSettings.profilePattern();
        if (style == MyModSettings.PATTERN_OFF || width <= 0 || height <= 0) {
            return;
        }
        final int color = MyModSettings.effectivePatternColor();
        final float brightness = MyModSettings.starsAlpha() / 100f;
        if (brightness <= 0) {
            return;
        }
        final int save = canvas.save();
        canvas.clipRect(0, 0, width, height);
        switch (style) {
            case MyModSettings.PATTERN_STARS:
                drawStars(canvas, width, height, color, brightness);
                break;
            case MyModSettings.PATTERN_AURORA:
                drawAurora(canvas, width, height, color, brightness);
                break;
            case MyModSettings.PATTERN_GRID:
                drawGrid(canvas, width, height, color, brightness);
                break;
        }
        canvas.restoreToCount(save);
    }

    private static void drawStars(Canvas canvas, int width, int height, int color, float brightness) {
        final int r = Color.red(color);
        final int g = Color.green(color);
        final int b = Color.blue(color);
        final int count = Math.max(20, Math.round(70 * MyModSettings.starsDensity() / 100f));
        for (int i = 0; i < count; i++) {
            final float x = rnd(i, 41) * width;
            final float y = rnd(i, 47) * height;
            final boolean bright = i % 9 == 0;
            final float radius = AndroidUtilities.dp(bright ? 1.4f + rnd(i, 53) : 0.4f + rnd(i, 53) * 0.7f);
            int alpha = Math.round((bright ? 130 + rnd(i, 59) * 90 : 35 + rnd(i, 59) * 70) * brightness);
            alpha = Math.min(255, alpha);
            if (alpha <= 0) {
                continue;
            }
            if (bright) {
                glowPaint.setColor(((alpha / 3) << 24) | (r << 16) | (g << 8) | b);
                canvas.drawCircle(x, y, radius * 4.2f, glowPaint);
            }
            paint.setColor((alpha << 24) | (r << 16) | (g << 8) | b);
            canvas.drawCircle(x, y, radius, paint);
            if (bright) {
                final float len = radius * 4.6f;
                canvas.drawRect(x - len, y - AndroidUtilities.dp(0.4f), x + len, y + AndroidUtilities.dp(0.4f), paint);
                canvas.drawRect(x - AndroidUtilities.dp(0.4f), y - len, x + AndroidUtilities.dp(0.4f), y + len, paint);
            }
        }
    }

    private static void drawAurora(Canvas canvas, int width, int height, int color, float brightness) {
        final int r = Color.red(color);
        final int g = Color.green(color);
        final int b = Color.blue(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        for (int band = 0; band < 3; band++) {
            final float baseY = height * (0.22f + band * 0.23f);
            final float amplitude = height * (0.06f + band * 0.015f);
            path.reset();
            for (int step = 0; step <= 24; step++) {
                final float x = width * step / 24f;
                final float y = baseY + (float) Math.sin(step * 0.55f + band * 1.7f) * amplitude;
                if (step == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            final int alpha = Math.min(90, Math.round((26 + band * 12) * brightness));
            paint.setStrokeWidth(AndroidUtilities.dp(30f));
            paint.setColor((alpha << 24) | (r << 16) | (g << 8) | b);
            canvas.drawPath(path, paint);
            paint.setStrokeWidth(AndroidUtilities.dp(4f));
            paint.setColor((Math.min(180, alpha * 2) << 24) | (r << 16) | (g << 8) | b);
            canvas.drawPath(path, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    private static void drawGrid(Canvas canvas, int width, int height, int color, float brightness) {
        final int r = Color.red(color);
        final int g = Color.green(color);
        final int b = Color.blue(color);
        final int alpha = Math.min(60, Math.round(22 * brightness));
        if (alpha <= 0) {
            return;
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(AndroidUtilities.dp(0.7f));
        paint.setColor((alpha << 24) | (r << 16) | (g << 8) | b);
        final float step = AndroidUtilities.dp(38f);
        for (float x = -height; x < width; x += step) {
            canvas.drawLine(x, 0, x + height, height, paint);
        }
        for (float x = 0; x < width + height; x += step) {
            canvas.drawLine(x, 0, x - height, height, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        final int nodeAlpha = Math.min(120, Math.round(60 * brightness));
        for (int i = 0; i < 6; i++) {
            final float x = rnd(i, 61) * width;
            final float y = rnd(i, 67) * height;
            glowPaint.setColor(((nodeAlpha / 3) << 24) | (r << 16) | (g << 8) | b);
            canvas.drawCircle(x, y, AndroidUtilities.dp(9f), glowPaint);
            paint.setColor((nodeAlpha << 24) | (r << 16) | (g << 8) | b);
            canvas.drawCircle(x, y, AndroidUtilities.dp(1.8f), paint);
        }
    }
}
