package org.telegram.ui.mymod;

import android.graphics.Canvas;
import android.graphics.Paint;

import org.telegram.messenger.AndroidUtilities;

/**
 * The MyMod star field. Deterministic, cheap, drawn straight on top of whatever
 * screen it belongs to. Density and brightness are configurable, and the whole
 * thing can be switched off in the settings.
 */
public class MyModStars {

    private static final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private MyModStars() {
    }

    private static float rnd(int index, int salt) {
        double v = Math.sin(index * 12.9898 + salt * 78.233) * 43758.5453;
        return (float) (v - Math.floor(v));
    }

    public static void draw(Canvas canvas, int width, int top, int bottom) {
        draw(canvas, width, top, bottom, 0);
    }

    public static void draw(Canvas canvas, int width, int top, int bottom, int salt) {
        if (!MyModSettings.starsEnabled() || width <= 0 || bottom <= top) {
            return;
        }
        final float density = MyModSettings.starsDensity() / 100f;
        final float brightness = MyModSettings.starsAlpha() / 100f;
        if (density <= 0 || brightness <= 0) {
            return;
        }
        final int count = Math.max(8, Math.round(52 * density));
        final float height = bottom - top;
        final int save = canvas.save();
        canvas.clipRect(0, top, width, bottom);
        for (int i = 0; i < count; i++) {
            final float x = rnd(i, salt + 7) * width;
            final float y = top + rnd(i, salt + 13) * height;
            final float r = AndroidUtilities.dp(0.55f) + rnd(i, salt + 19) * AndroidUtilities.dp(1.15f);
            int alpha = Math.round((20 + rnd(i, salt + 23) * 78) * brightness);
            if (alpha <= 0) {
                continue;
            }
            alpha = Math.min(255, alpha);
            paint.setColor((alpha << 24) | 0xFFFFFF);
            canvas.drawCircle(x, y, r, paint);
            if (i % 7 == 0) {
                // a soft violet halo and a tiny cross, like a real star
                final int glow = Math.max(6, alpha / 4);
                paint.setColor((glow << 24) | 0xB9A8FF);
                canvas.drawCircle(x, y, r * 3.4f, paint);
                paint.setColor((Math.min(255, alpha + 40) << 24) | 0xFFFFFF);
                canvas.drawLine(x - r * 2.6f, y, x + r * 2.6f, y, paint);
                canvas.drawLine(x, y - r * 2.6f, x, y + r * 2.6f, paint);
            }
        }
        canvas.restoreToCount(save);
    }
}
