package org.telegram.ui.mymod;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;

/**
 * The ring around the profile avatar. Six looks, one colour picker.
 */
public class MyModRingView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final boolean round;
    private Shader gradient;
    private int gradientWidth;
    private int gradientColor;

    public MyModRingView(Context context, boolean round) {
        super(context);
        this.round = round;
        paint.setStyle(Paint.Style.STROKE);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private float corner(float size) {
        return round ? size / 2f : size * 0.38f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int style = MyModSettings.profileRingStyle();
        if (style == MyModSettings.RING_OFF) {
            return;
        }
        final float w = getWidth();
        final float h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        final int color = MyModSettings.effectiveRingColor();
        final float inset = AndroidUtilities.dp(1.5f);
        final float radius = corner(Math.min(w, h));
        rect.set(inset, inset, w - inset, h - inset);

        switch (style) {
            case MyModSettings.RING_THIN: {
                paint.setShader(null);
                paint.setPathEffect(null);
                paint.setStrokeWidth(AndroidUtilities.dp(2f));
                paint.setColor(color);
                canvas.drawRoundRect(rect, radius, radius, paint);
                break;
            }
            case MyModSettings.RING_DOUBLE: {
                paint.setShader(null);
                paint.setPathEffect(null);
                paint.setStrokeWidth(AndroidUtilities.dp(2.2f));
                paint.setColor(color);
                canvas.drawRoundRect(rect, radius, radius, paint);
                final float gap = AndroidUtilities.dp(5f);
                rect.inset(gap, gap);
                paint.setStrokeWidth(AndroidUtilities.dp(1f));
                paint.setColor(withAlpha(color, 150));
                canvas.drawRoundRect(rect, Math.max(0, radius - gap), Math.max(0, radius - gap), paint);
                break;
            }
            case MyModSettings.RING_GRADIENT: {
                paint.setPathEffect(null);
                if (gradient == null || gradientWidth != (int) w || gradientColor != color) {
                    gradient = new LinearGradient(0, 0, w, h,
                            new int[]{color, blendWithWhite(color, 0.65f), color},
                            new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
                    gradientWidth = (int) w;
                    gradientColor = color;
                }
                paint.setShader(gradient);
                paint.setStrokeWidth(AndroidUtilities.dp(3f));
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setShader(null);
                break;
            }
            case MyModSettings.RING_DASHED: {
                paint.setShader(null);
                paint.setPathEffect(new DashPathEffect(new float[]{
                        AndroidUtilities.dp(6f), AndroidUtilities.dp(4f)}, 0));
                paint.setStrokeWidth(AndroidUtilities.dp(2.2f));
                paint.setColor(color);
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setPathEffect(null);
                break;
            }
            case MyModSettings.RING_GLOW: {
                paint.setShader(null);
                paint.setPathEffect(null);
                for (int i = 3; i >= 1; i--) {
                    paint.setStrokeWidth(AndroidUtilities.dp(2f) + AndroidUtilities.dp(2.4f) * i);
                    paint.setColor(withAlpha(color, 26 + (3 - i) * 16));
                    canvas.drawRoundRect(rect, radius, radius, paint);
                }
                paint.setStrokeWidth(AndroidUtilities.dp(2.4f));
                paint.setColor(blendWithWhite(color, 0.25f));
                canvas.drawRoundRect(rect, radius, radius, paint);
                break;
            }
        }
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static int blendWithWhite(int color, float amount) {
        return Color.argb(Color.alpha(color),
                Math.round(Color.red(color) + (255 - Color.red(color)) * amount),
                Math.round(Color.green(color) + (255 - Color.green(color)) * amount),
                Math.round(Color.blue(color) + (255 - Color.blue(color)) * amount));
    }
}
