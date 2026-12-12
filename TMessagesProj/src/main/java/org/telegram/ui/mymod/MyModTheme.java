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
        colors.put(Theme.key_chat_inBubble, 0xFF141220);
        colors.put(Theme.key_chat_inBubbleSelected, 0xFF1C1830);
        colors.put(Theme.key_chat_inBubbleShadow, 0xFF000000);
        colors.put(Theme.key_chat_outBubble, 0xFF2A1F5C);
        colors.put(Theme.key_chat_outBubbleSelected, 0xFF352770);
        colors.put(Theme.key_chat_outBubbleShadow, 0xFF000000);
        colors.put(Theme.key_chat_outBubbleGradient1, 0);
        colors.put(Theme.key_chat_outBubbleGradient2, 0);
        colors.put(Theme.key_chat_outBubbleGradient3, 0);

        // violet accent
        colors.put(Theme.key_chat_messagePanelSend, MyModSettings.ACCENT);
        colors.put(Theme.key_chats_actionBackground, MyModSettings.ACCENT);
        colors.put(Theme.key_chats_actionPressedBackground, MyModSettings.ACCENT_DARK);
        colors.put(Theme.key_switchTrackBlueChecked, MyModSettings.ACCENT);
        colors.put(Theme.key_featuredStickers_addButton, MyModSettings.ACCENT);
        colors.put(Theme.key_featuredStickers_addButtonPressed, MyModSettings.ACCENT_DARK);
        colors.put(Theme.key_chat_inReplyLine, MyModSettings.ACCENT);
        colors.put(Theme.key_chat_outReplyLine, MyModSettings.ACCENT);
        colors.put(Theme.key_chat_inReplyNameText, 0xFFB7AAFF);
        colors.put(Theme.key_chat_outReplyNameText, 0xFFD6CFFF);
        colors.put(Theme.key_chats_unreadCounter, MyModSettings.ACCENT);
        colors.put(Theme.key_chats_unreadCounterMuted, 0xFF4A4658);
        colors.put(Theme.key_dialogButton, MyModSettings.ACCENT);
        colors.put(Theme.key_windowBackgroundWhiteBlueText, MyModSettings.ACCENT);
        colors.put(Theme.key_windowBackgroundWhiteBlueText2, MyModSettings.ACCENT);
        colors.put(Theme.key_windowBackgroundWhiteBlueText4, MyModSettings.ACCENT);
        colors.put(Theme.key_windowBackgroundWhiteBlueHeader, MyModSettings.ACCENT);
    }
}
