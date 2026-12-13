package org.telegram.ui.mymod;

import android.graphics.Canvas;

/**
 * One entry point for the chat decoration.
 */
public class MyModDecor {

    private MyModDecor() {
    }

    public static void draw(Canvas canvas, int width, int top, int bottom, int salt) {
        draw(canvas, width, top, bottom, salt, 0);
    }

    public static void draw(Canvas canvas, int width, int top, int bottom, int salt, float scrollOffset) {
        if (MyModSettings.chatStyle() == MyModSettings.CHAT_STYLE_STARS) {
            MyModStars.draw(canvas, width, top, bottom, salt, scrollOffset);
        }
    }
}
