package org.telegram.ui.mymod;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/**
 * WGram preferences. Stored in the same "mainconfig" file as the rest of the app.
 */
public class MyModSettings {

    public static final int ACCENT = 0xFF8B7CFF;
    public static final int ACCENT_DARK = 0xFF6C4CF1;

    // ---- palettes ----

    public static final int[] ACCENT_COLORS = {
            0xFF8B7CFF,
            0xFF4F7CFF,
            0xFF35C2A0,
            0xFFE0487A,
            0xFFE89B3C,
            0xFFB06CFF,
            0xFF2FBFD8,
            0xFFF2F0FF
    };

    public static final String[] ACCENT_NAMES = {
            "Фиолетовый", "Синий", "Изумруд", "Розовый", "Янтарь", "Пурпур", "Лазурь", "Жемчуг"
    };

    public static final int[] BUBBLE_IN_COLORS = {
            0xFF141220,
            0xFF101A2E,
            0xFF12211C,
            0xFF241424,
            0xFF1E1A18,
            0xFF101010
    };

    public static final String[] BUBBLE_IN_NAMES = {
            "Ночной", "Синий", "Зелёный", "Сливовый", "Тёплый", "Графит"
    };

    public static final int[] BUBBLE_OUT_COLORS = {
            0xFF2A1F5C,
            0xFF1B3A6B,
            0xFF154B3F,
            0xFF5A1F45,
            0xFF4A2E10,
            0xFF2A2A2A
    };

    public static final String[] BUBBLE_OUT_NAMES = {
            "Индиго", "Океан", "Изумруд", "Магента", "Янтарь", "Сталь"
    };

    public static final int[] STAR_COLORS = {
            0xFFFFFFFF,
            0xFFBFE3FF,
            0xFFFFE1A8,
            0xFFD9C9FF,
            0xFFFFC2D4,
            0xFFB8FFE0
    };

    public static final String[] STAR_COLOR_NAMES = {
            "Белый", "Ледяной", "Золотой", "Фиолетовый", "Розовый", "Мятный"
    };

    public static final int[] RING_COLORS = {
            0,
            0xFF8B7CFF,
            0xFF4F7CFF,
            0xFF35C2A0,
            0xFFFFE1A8,
            0xFFFFC2D4,
            0xFFF2F0FF
    };

    public static final String[] RING_COLOR_NAMES = {
            "Авто", "Фиолетовый", "Синий", "Изумруд", "Золотой", "Розовый", "Белый"
    };

    public static final int[] PROFILE_COLORS = {
            0,
            0xFF6C4CF1,
            0xFF3B4FF5,
            0xFF0F8F7E,
            0xFFD33A5E,
            0xFFE08A1E,
            0xFF2A2A32,
            0xFF4A2E8A
    };

    public static final String[] PROFILE_COLOR_NAMES = {
            "Авто",
            "Фиолетовый",
            "Синий",
            "Бирюзовый",
            "Малиновый",
            "Янтарный",
            "Графит",
            "Индиго"
    };

    // ---- chat decoration ----

    public static final int CHAT_STYLE_STARS = 0;
    public static final int CHAT_STYLE_OFF = 1;

    // ---- profile ring styles ----

    public static final int RING_OFF = 0;
    public static final int RING_THIN = 1;
    public static final int RING_DOUBLE = 2;
    public static final int RING_GRADIENT = 3;
    public static final int RING_DASHED = 4;
    public static final int RING_GLOW = 5;

    public static final String[] RING_STYLE_NAMES = {
            "Без обводки", "Тонкая", "Двойная", "Градиент", "Пунктир", "Свечение"
    };

    // ---- profile patterns ----

    public static final int PATTERN_OFF = 0;
    public static final int PATTERN_STARS = 1;
    public static final int PATTERN_AURORA = 2;
    public static final int PATTERN_GRID = 3;

    public static final String[] PATTERN_NAMES = {
            "Без узора", "Звёзды", "Аврора", "Сетка"
    };

    private MyModSettings() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", Context.MODE_PRIVATE);
    }

    private static void putBoolean(String key, boolean value) {
        prefs().edit().putBoolean(key, value).apply();
    }

    private static void putInt(String key, int value) {
        prefs().edit().putInt(key, value).apply();
    }

    private static void putString(String key, String value) {
        prefs().edit().putString(key, value).apply();
    }

    // ---- appearance ----

    public static boolean darkAlways() {
        return prefs().getBoolean("mymod_dark_always", true);
    }

    public static void setDarkAlways(boolean value) {
        putBoolean("mymod_dark_always", value);
    }

    // ---- chat style ----

    /** 0 = stars, anything else = off. The old "forest" value (1) maps to off. */
    public static int chatStyle() {
        return prefs().getInt("mymod_chat_style", CHAT_STYLE_STARS) == CHAT_STYLE_STARS ? CHAT_STYLE_STARS : CHAT_STYLE_OFF;
    }

    public static void setChatStyle(int value) {
        putInt("mymod_chat_style", value == CHAT_STYLE_STARS ? CHAT_STYLE_STARS : CHAT_STYLE_OFF);
    }

    public static boolean starsEnabled() {
        return chatStyle() == CHAT_STYLE_STARS;
    }

    public static void setStarsEnabled(boolean value) {
        setChatStyle(value ? CHAT_STYLE_STARS : CHAT_STYLE_OFF);
    }

    /** 0..300, 100 = default. */
    public static int starsAlpha() {
        return prefs().getInt("mymod_stars_alpha", 140);
    }

    public static void setStarsAlpha(int value) {
        putInt("mymod_stars_alpha", Math.max(0, Math.min(300, value)));
    }

    /** 0..300, 100 = default. */
    public static int starsDensity() {
        return prefs().getInt("mymod_stars_density", 160);
    }

    public static void setStarsDensity(int value) {
        putInt("mymod_stars_density", Math.max(0, Math.min(300, value)));
    }

    public static int starsColor() {
        return prefs().getInt("mymod_stars_color", 0xFFFFFFFF);
    }

    public static void setStarsColor(int value) {
        putInt("mymod_stars_color", value);
    }

    // ---- palette ----

    public static int accentColor() {
        return prefs().getInt("mymod_accent_color", ACCENT);
    }

    public static void setAccentColor(int value) {
        putInt("mymod_accent_color", value);
    }

    public static int bubbleInColor() {
        return prefs().getInt("mymod_bubble_in", 0xFF141220);
    }

    public static void setBubbleInColor(int value) {
        putInt("mymod_bubble_in", value);
    }

    public static int bubbleOutColor() {
        return prefs().getInt("mymod_bubble_out", 0xFF2A1F5C);
    }

    public static void setBubbleOutColor(int value) {
        putInt("mymod_bubble_out", value);
    }

    // ---- chat background ----

    public static String chatBgPath() {
        return prefs().getString("mymod_chat_bg", null);
    }

    public static void setChatBgPath(String path) {
        prefs().edit().putString("mymod_chat_bg", path).apply();
        MyModChatBg.invalidate();
    }

    public static boolean hasChatBg() {
        String path = chatBgPath();
        return path != null && !path.isEmpty();
    }

    /** 0..100, how much the background is darkened. */
    public static int chatBgDim() {
        return prefs().getInt("mymod_chat_bg_dim", 65);
    }

    public static void setChatBgDim(int value) {
        putInt("mymod_chat_bg_dim", Math.max(0, Math.min(100, value)));
    }

    // ---- profile ----

    /** 0 = follow the profile, otherwise an ARGB colour for the whole profile. */
    public static int profileColor() {
        return prefs().getInt("mod_profile_bg_color", 0);
    }

    public static void setProfileColor(int color) {
        putInt("mod_profile_bg_color", color);
    }

    public static int profileRingStyle() {
        return prefs().getInt("mymod_profile_ring", RING_GRADIENT);
    }

    public static void setProfileRingStyle(int value) {
        putInt("mymod_profile_ring", value);
    }

    /** 0 = follow the accent. */
    public static int profileRingColor() {
        return prefs().getInt("mymod_ring_color", 0);
    }

    public static void setProfileRingColor(int value) {
        putInt("mymod_ring_color", value);
    }

    public static int effectiveRingColor() {
        final int color = profileRingColor();
        return color == 0 ? accentColor() : color;
    }

    public static int profilePattern() {
        return prefs().getInt("mymod_profile_pattern", PATTERN_STARS);
    }

    public static void setProfilePattern(int value) {
        putInt("mymod_profile_pattern", value);
    }

    /** 0 = follow the stars colour. */
    public static int patternColor() {
        return prefs().getInt("mymod_pattern_color", 0);
    }

    public static void setPatternColor(int value) {
        putInt("mymod_pattern_color", value);
    }

    public static int effectivePatternColor() {
        final int color = patternColor();
        return color == 0 ? starsColor() : color;
    }

    public static String bannerPath() {
        return prefs().getString("mymod_profile_banner", null);
    }

    public static void setBannerPath(String path) {
        prefs().edit().putString("mymod_profile_banner", path).apply();
        MyModBanner.invalidate();
    }

    public static boolean hasBanner() {
        String path = bannerPath();
        return path != null && !path.isEmpty();
    }

    public static String profileStickerPath() {
        return prefs().getString("mymod_profile_sticker", null);
    }

    public static void setProfileStickerPath(String path) {
        prefs().edit().putString("mymod_profile_sticker", path).apply();
        MyModSticker.invalidate();
    }

    public static boolean hasProfileSticker() {
        String path = profileStickerPath();
        return path != null && !path.isEmpty();
    }

    // ---- ghost ----

    public static boolean ghostOnline() {
        return prefs().getBoolean("mymod_ghost_online", false);
    }

    public static void setGhostOnline(boolean value) {
        putBoolean("mymod_ghost_online", value);
    }

    public static boolean ghostDeleted() {
        return prefs().getBoolean("mymod_ghost_deleted", false);
    }

    public static void setGhostDeleted(boolean value) {
        putBoolean("mymod_ghost_deleted", value);
    }

    public static boolean ghostTyping() {
        return prefs().getBoolean("mymod_ghost_typing", false);
    }

    public static void setGhostTyping(boolean value) {
        putBoolean("mymod_ghost_typing", value);
    }

    public static boolean ghostRead() {
        return prefs().getBoolean("mymod_ghost_read", false);
    }

    public static void setGhostRead(boolean value) {
        putBoolean("mymod_ghost_read", value);
    }

    // ---- chat lock ----

    public static String lockPinHash() {
        return prefs().getString("mymod_lock_pin", null);
    }

    public static void setLockPinHash(String hash) {
        putString("mymod_lock_pin", hash);
    }

    public static String lockedChats() {
        return prefs().getString("mymod_locked_chats", "");
    }

    public static void setLockedChats(String value) {
        putString("mymod_locked_chats", value);
    }
}
