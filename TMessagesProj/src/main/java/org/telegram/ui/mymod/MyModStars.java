package org.telegram.ui.mymod;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import org.telegram.messenger.AndroidUtilities;

/**
 * The WGram star field. Deterministic, cheap, drawn straight on top of whatever
 * screen it belongs to. Density, brightness and tint are configurable.
 *
 * The layout has three tiers: a dense dust of tiny stars, medium stars with a soft
 * halo, and a few bright ones with a cross flare, which reads as a real sky.
 */
public class MyModStars {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private MyModStars() {
    }

    private static float rnd(int index, int salt) {
        double v = Math.sin(index * 12.9898 + salt * 78.233) * 43758.5453;
        return (float) (v - Math.floor(v));
    }

    private static float wrap(float value, float span) {
        if (span <= 0) {
            return 0;
        }
        float v = value % span;
        return v < 0 ? v + span : v;
    }

    public static void draw(Canvas canvas, int width, int top, int bottom) {
        draw(canvas, width, top, bottom, 0, 0);
    }

    public static void draw(Canvas canvas, int width, int top, int bottom, int salt) {
        draw(canvas, width, top, bottom, salt, 0);
    }

    /**
     * @param scrollOffset how far the content under the stars is scrolled; the stars
     *                     drift a little with it, so the list does not look flat.
     */
    public static void draw(Canvas canvas, int width, int top, int bottom, int salt, float scrollOffset) {
        if (!MyModSettings.starsEnabled() || width <= 0 || bottom <= top) {
            return;
        }
        final float density = MyModSettings.starsDensity() / 100f;
        final float brightness = MyModSettings.starsAlpha() / 100f;
        if (density <= 0 || brightness <= 0) {
            return;
        }

        final int tint = MyModSettings.starsColor();
        final int tintR = Color.red(tint);
        final int tintG = Color.green(tint);
        final int tintB = Color.blue(tint);
        final int whiteR = (tintR + 255 * 2) / 3;
        final int whiteG = (tintG + 255 * 2) / 3;
        final int whiteB = (tintB + 255 * 2) / 3;

        final int count = Math.max(12, Math.round(110 * density));
        final float height = bottom - top;
        final float drift = scrollOffset * 0.32f;

        final int save = canvas.save();
        canvas.clipRect(0, top, width, bottom);

        for (int i = 0; i < count; i++) {
            final float x = rnd(i, salt + 7) * width;
            final float y = top + wrap(rnd(i, salt + 13) * height + drift, height);

            final boolean bright = i % 11 == 0;
            final boolean medium = !bright && i % 3 == 0;

            final float radius;
            final float baseAlpha;
            if (bright) {
                radius = AndroidUtilities.dp(1.5f) + rnd(i, salt + 19) * AndroidUtilities.dp(1.1f);
                baseAlpha = 150 + rnd(i, salt + 23) * 105;
            } else if (medium) {
                radius = AndroidUtilities.dp(0.8f) + rnd(i, salt + 19) * AndroidUtilities.dp(0.8f);
                baseAlpha = 80 + rnd(i, salt + 23) * 95;
            } else {
                radius = AndroidUtilities.dp(0.35f) + rnd(i, salt + 19) * AndroidUtilities.dp(0.5f);
                baseAlpha = 30 + rnd(i, salt + 23) * 65;
            }

            int alpha = Math.round(baseAlpha * brightness);
            if (alpha <= 0) {
                continue;
            }
            alpha = Math.min(255, alpha);

            // a subtle temperature variation, blue-ish and warm-ish stars side by side
            final float warm = rnd(i, salt + 31);
            final int coreR = warm > 0.75f ? Math.min(255, whiteR + 0) : whiteR;
            final int coreG = warm > 0.75f ? Math.min(255, whiteG - 6) : whiteG;
            final int coreB = warm > 0.75f ? Math.min(255, whiteB - 30) : whiteB;

            // the halo
            final int haloAlpha = bright ? Math.min(120, alpha / 2) : (medium ? Math.min(70, alpha / 3) : 0);
            if (haloAlpha > 0) {
                haloPaint.setColor((haloAlpha << 24) | (tintR << 16) | (tintG << 8) | tintB);
                canvas.drawCircle(x, y, radius * (bright ? 4.2f : 3.0f), haloPaint);
            }

            paint.setColor((alpha << 24) | (coreR << 16) | (coreG << 8) | coreB);
            canvas.drawCircle(x, y, radius, paint);

            if (bright) {
                // diffraction spikes, fading out at the ends
                final int spikeAlpha = Math.min(220, alpha + 30);
                paint.setColor((spikeAlpha << 24) | (coreR << 16) | (coreG << 8) | coreB);
                final float len = radius * 5.2f;
                final float thin = Math.max(AndroidUtilities.dp(0.4f), radius * 0.22f);
                canvas.drawRect(x - len, y - thin, x + len, y + thin, paint);
                canvas.drawRect(x - thin, y - len, x + thin, y + len, paint);
            }
        }

        canvas.restoreToCount(save);
    }
}
