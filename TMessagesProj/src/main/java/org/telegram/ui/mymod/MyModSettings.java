package org.telegram.ui.mymod;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

/**
 * MyMod preferences. Stored in the same "mainconfig" file as the rest of the app,
 * so the profile colour key stays compatible with the earlier builds.
 */
public class MyModSettings {

    public static final int ACCENT = 0xFF8B7CFF;
    public static final int ACCENT_DARK = 0xFF6C4CF1;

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

    // ---- appearance ----

    public static boolean darkAlways() {
        return prefs().getBoolean("mymod_dark_always", true);
    }

    public static void setDarkAlways(boolean value) {
        putBoolean("mymod_dark_always", value);
    }

    // ---- stars ----

    public static boolean starsEnabled() {
        return prefs().getBoolean("mymod_stars", true);
    }

    public static void setStarsEnabled(boolean value) {
        putBoolean("mymod_stars", value);
    }

    /** 0..200, 100 = default. */
    public static int starsAlpha() {
        return prefs().getInt("mymod_stars_alpha", 100);
    }

    public static void setStarsAlpha(int value) {
        putInt("mymod_stars_alpha", value);
    }

    /** 0..200, 100 = default. */
    public static int starsDensity() {
        return prefs().getInt("mymod_stars_density", 100);
    }

    public static void setStarsDensity(int value) {
        putInt("mymod_stars_density", value);
    }

    // ---- profile ----

    /** 0 = follow the profile, otherwise an ARGB colour for the whole profile. */
    public static int profileColor() {
        return prefs().getInt("mod_profile_bg_color", 0);
    }

    public static void setProfileColor(int color) {
        putInt("mod_profile_bg_color", color);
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
}
