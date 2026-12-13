package org.telegram.ui.mymod;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import org.telegram.messenger.FileLog;

/**
 * A transparent image next to the profile bio: "any sticker as a picture".
 */
public class MyModSticker {

    private static final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final Rect srcRect = new Rect();
    private static final RectF dstRect = new RectF();

    private static Bitmap bitmap;
    private static String loadedPath;

    private MyModSticker() {
    }

    public static void invalidate() {
        if (bitmap != null) {
            bitmap.recycle();
        }
        bitmap = null;
        loadedPath = null;
    }

    public static boolean hasSticker() {
        return MyModSettings.hasProfileSticker();
    }

    private static Bitmap getBitmap() {
        final String path = MyModSettings.profileStickerPath();
        if (path == null || path.isEmpty()) {
            return null;
        }
        if (bitmap != null && !bitmap.isRecycled() && path.equals(loadedPath)) {
            return bitmap;
        }
        invalidate();
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            int sample = 1;
            final int target = 512;
            while (bounds.outWidth / (sample * 2) >= target || bounds.outHeight / (sample * 2) >= target) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            bitmap = BitmapFactory.decodeFile(path, opts);
            loadedPath = path;
        } catch (Throwable e) {
            FileLog.e(e);
            bitmap = null;
        }
        return bitmap;
    }

    /**
     * Draws the sticker fitted into the rect, keeping its aspect. Returns true when drawn.
     */
    public static boolean draw(Canvas canvas, float left, float top, float right, float bottom) {
        final Bitmap bmp = getBitmap();
        if (bmp == null || bmp.isRecycled() || right <= left || bottom <= top) {
            return false;
        }
        final float scale = Math.min((right - left) / bmp.getWidth(), (bottom - top) / bmp.getHeight());
        final float drawW = bmp.getWidth() * scale;
        final float drawH = bmp.getHeight() * scale;
        final float cx = (left + right) / 2f;
        final float cy = (top + bottom) / 2f;
        dstRect.set(cx - drawW / 2f, cy - drawH / 2f, cx + drawW / 2f, cy + drawH / 2f);
        srcRect.set(0, 0, bmp.getWidth(), bmp.getHeight());
        canvas.drawBitmap(bmp, srcRect, dstRect, paint);
        return true;
    }

    public static boolean draw(Canvas canvas, int width, int height) {
        return draw(canvas, 0, 0, width, height);
    }
}
