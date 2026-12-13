package org.telegram.ui.mymod;

import android.graphics.Color;
import android.util.SparseIntArray;

import org.telegram.ui.ActionBar.Theme;

/**
 * Turns any dark theme into the MyMod black one: pure black surfaces, violet accent.
 * Applied right after a theme file is parsed, so every screen picks it up.
 * Light themes are left untouched.
 */
public class MyModTheme {

    private MyModTheme() {
    }

    private static int luminance(int color) {
        return Math.round(Color.red(color) * 0.299f + Color.green(color) * 0.587f + Color.blue(color) * 0.114f);
    }

    private static int lighten(int color, float amount) {
        return Color.argb(Color.alpha(color),
                Math.min(255, Math.round(Color.red(color) + (255 - Color.red(color)) * amount)),
                Math.min(255, Math.round(Color.green(color) + (255 - Color.green(color)) * amount)),
                Math.min(255, Math.round(Color.blue(color) + (255 - Color.blue(color)) * amount)));
    }

    private static int darken(int color, float amount) {
        return Color.argb(Color.alpha(color),
                Math.round(Color.red(color) * (1f - amount)),
                Math.round(Color.green(color) * (1f - amount)),
                Math.round(Color.blue(color) * (1f - amount)));
    }

    private static int blendWithWhite(int color, float amount) {
        return Color.argb(Color.alpha(color),
                Math.round(Color.red(color) + (255 - Color.red(color)) * amount),
                Math.round(Color.green(color) + (255 - Color.green(color)) * amount),
                Math.round(Color.blue(color) + (255 - Color.blue(color)) * amount));
    }

    public static void apply(SparseIntArray colors) {
        if (colors == null || !MyModSettings.darkAlways()) {
            return;
        }
        final int background = colors.get(Theme.key_windowBackgroundWhite, 0);
        if (background != 0 && luminance(background) > 110) {
            // a light theme: keep it as the user chose it
            return;
        }

        // surfaces
        colors.put(Theme.key_windowBackgroundWhite, 0xFF000000);
        colors.put(Theme.key_windowBackgroundGray, 0xFF000000);
        colors.put(Theme.key_windowBackgroundGrayShadow, 0xFF000000);
        colors.put(Theme.key_actionBarDefault, 0xFF000000);
        colors.put(Theme.key_actionBarActionModeDefault, 0xFF000000);
        colors.put(Theme.key_chats_menuBackground, 0xFF000000);
        colors.put(Theme.key_actionBarDefaultSelector, 0xFF15131F);
        colors.put(Theme.key_divider, 0xFF1A1822);
        colors.put(Theme.key_graySection, 0xFF0D0B14);
        colors.put(Theme.key_listSelector, 0x1FFFFFFF);

        // chat wallpaper: pure black instead of the grey night one
        colors.put(Theme.key_chat_wallpaper, 0xFF000000);
        colors.put(Theme.key_chat_wallpaper_gradient_to1, 0xFF000000);
        colors.put(Theme.key_chat_wallpaper_gradient_to2, 0xFF000000);
        colors.put(Theme.key_chat_wallpaper_gradient_to3, 0xFF000000);
        colors.put(Theme.key_chat_wallpaper_gradient_rotation, 0);
        colors.put(Theme.key_chat_serviceBackground, 0xFF000000);
        colors.put(Theme.key_chat_messagePanelBackground, 0xFF000000);

        // bubbles
        final int bubbleIn = MyModSettings.bubbleInColor();
        final int bubbleOut = MyModSettings.bubbleOutColor();
        colors.put(Theme.key_chat_inBubble, bubbleIn);
        colors.put(Theme.key_chat_inBubbleSelected, lighten(bubbleIn, 0.10f));
        colors.put(Theme.key_chat_inBubbleShadow, 0xFF000000);
        colors.put(Theme.key_chat_outBubble, bubbleOut);
        colors.put(Theme.key_chat_outBubbleSelected, lighten(bubbleOut, 0.12f));
        colors.put(Theme.key_chat_outBubbleShadow, 0xFF000000);
        colors.put(Theme.key_chat_outBubbleGradient1, 0);
        colors.put(Theme.key_chat_outBubbleGradient2, 0);
        colors.put(Theme.key_chat_outBubbleGradient3, 0);

        // accent, chosen in the palette editor
        final int accent = MyModSettings.accentColor();
        final int accentDark = darken(accent, 0.22f);
        final int accentSoft = blendWithWhite(accent, 0.55f);
        final int accentSofter = blendWithWhite(accent, 0.75f);
        colors.put(Theme.key_chat_messagePanelSend, accent);
        colors.put(Theme.key_chats_actionBackground, accent);
        colors.put(Theme.key_chats_actionPressedBackground, accentDark);
        colors.put(Theme.key_switchTrackBlueChecked, accent);
        colors.put(Theme.key_featuredStickers_addButton, accent);
        colors.put(Theme.key_featuredStickers_addButtonPressed, accentDark);
        colors.put(Theme.key_chat_inReplyLine, accent);
        colors.put(Theme.key_chat_outReplyLine, accent);
        colors.put(Theme.key_chat_inReplyNameText, accentSoft);
        colors.put(Theme.key_chat_outReplyNameText, accentSofter);
        colors.put(Theme.key_chats_unreadCounter, accent);
        colors.put(Theme.key_chats_unreadCounterMuted, 0xFF4A4658);
        colors.put(Theme.key_dialogButton, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText2, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText4, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueHeader, accent);
    }
}
