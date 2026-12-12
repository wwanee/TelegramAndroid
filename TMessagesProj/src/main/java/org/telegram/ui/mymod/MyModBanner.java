package org.telegram.ui.mymod;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import org.telegram.messenger.FileLog;

/**
 * The photo behind the avatar on the profile screen.
 */
public class MyModBanner {

    private static final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final Rect srcRect = new Rect();
    private static final RectF dstRect = new RectF();

    private static Bitmap bitmap;
    private static String loadedPath;
    private static int loadedWidth;

    private MyModBanner() {
    }

    public static void invalidate() {
        if (bitmap != null) {
            bitmap.recycle();
        }
        bitmap = null;
        loadedPath = null;
        loadedWidth = 0;
    }

    public static boolean hasBanner() {
        return MyModSettings.hasBanner();
    }

    private static Bitmap load(String path, int targetWidth) {
        if (path == null) {
            return null;
        }
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return null;
            }
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= Math.max(targetWidth, 1)) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    private static Bitmap getBitmap(int width) {
        final String path = MyModSettings.bannerPath();
        if (path == null || path.isEmpty()) {
            return null;
        }
        if (bitmap != null && !bitmap.isRecycled() && path.equals(loadedPath) && Math.abs(width - loadedWidth) < width / 3) {
            return bitmap;
        }
        invalidate();
        bitmap = load(path, width);
        loadedPath = path;
        loadedWidth = width;
        return bitmap;
    }

    /**
     * Draws the banner centre-cropped into the given rect. Returns true when something was drawn.
     */
    public static boolean draw(Canvas canvas, int width, int height) {
        if (width <= 0 || height <= 0) {
            return false;
        }
        final Bitmap bmp = getBitmap(width);
        if (bmp == null || bmp.isRecycled()) {
            return false;
        }
        final float scale = Math.max(width / (float) bmp.getWidth(), height / (float) bmp.getHeight());
        final float srcWidth = width / scale;
        final float srcHeight = height / scale;
        final float srcLeft = (bmp.getWidth() - srcWidth) / 2f;
        final float srcTop = (bmp.getHeight() - srcHeight) / 2f;
        srcRect.set(Math.round(srcLeft), Math.round(srcTop),
                Math.round(srcLeft + srcWidth), Math.round(srcTop + srcHeight));
        dstRect.set(0, 0, width, height);
        canvas.drawBitmap(bmp, srcRect, dstRect, paint);
        return true;
    }
}
