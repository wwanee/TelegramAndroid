package org.telegram.ui.mymod;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import org.telegram.messenger.FileLog;

/**
 * The custom chat wallpaper with a parallax drift: it moves slower than the messages.
 */
public class MyModChatBg {

    private static final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Rect srcRect = new Rect();
    private static final RectF dstRect = new RectF();

    private static Bitmap bitmap;
    private static String loadedPath;
    private static int loadedWidth;

    private MyModChatBg() {
    }

    public static void invalidate() {
        if (bitmap != null) {
            bitmap.recycle();
        }
        bitmap = null;
        loadedPath = null;
        loadedWidth = 0;
    }

    private static Bitmap getBitmap(int width) {
        final String path = MyModSettings.chatBgPath();
        if (path == null || path.isEmpty()) {
            return null;
        }
        if (bitmap != null && !bitmap.isRecycled() && path.equals(loadedPath) && Math.abs(width - loadedWidth) < width / 3) {
            return bitmap;
        }
        invalidate();
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            int sample = 1;
            while (bounds.outWidth / (sample * 2) >= Math.max(width, 1)) {
                sample *= 2;
            }
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            bitmap = BitmapFactory.decodeFile(path, opts);
            loadedPath = path;
            loadedWidth = width;
        } catch (Throwable e) {
            FileLog.e(e);
            bitmap = null;
        }
        return bitmap;
    }

    /**
     * @param scrollOffset the chat list scroll, in pixels.
     */
    public static void draw(Canvas canvas, int width, int height, int scrollOffset) {
        if (width <= 0 || height <= 0 || !MyModSettings.hasChatBg()) {
            return;
        }
        final Bitmap bmp = getBitmap(width);
        if (bmp == null || bmp.isRecycled()) {
            return;
        }
        final float scale = Math.max(width / (float) bmp.getWidth(), height / (float) bmp.getHeight());
        final float srcWidth = width / scale;
        final float srcHeight = height / scale;
        final float drift = scrollOffset * 0.22f;
        final float maxShift = Math.max(0, bmp.getHeight() - srcHeight);
        float srcTop = (bmp.getHeight() - srcHeight) / 2f - drift * scale;
        if (srcTop < 0) {
            srcTop = maxShift > 0 ? srcTop % maxShift : 0;
            if (srcTop < 0) {
                srcTop += maxShift;
            }
        } else if (srcTop > maxShift) {
            srcTop = maxShift > 0 ? srcTop % maxShift : 0;
        }
        final float srcLeft = (bmp.getWidth() - srcWidth) / 2f;
        srcRect.set(Math.round(srcLeft), Math.round(srcTop),
                Math.round(srcLeft + srcWidth), Math.round(srcTop + srcHeight));
        dstRect.set(0, 0, width, height);
        canvas.drawBitmap(bmp, srcRect, dstRect, paint);

        final int dim = MyModSettings.chatBgDim();
        if (dim > 0) {
            scrimPaint.setColor((Math.round(255 * dim / 100f) << 24));
            canvas.drawRect(0, 0, width, height, scrimPaint);
        }
    }
}
