package org.telegram.ui.mymod;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * WGram settings: palette, stars, profile look, ghost mode, lock and stats.
 */
public class MyModSettingsActivity extends Activity {

    private static final int REQUEST_PICK_BANNER = 9001;
    private static final int REQUEST_PICK_STICKER = 9002;
    private static final int REQUEST_PICK_CHATBG = 9003;

    private static final int COLOR_BG = 0xFF000000;
    private static final int COLOR_CARD = 0xFF0C0A13;
    private static final int COLOR_STROKE = 0xFF1E1A2C;
    private static final int COLOR_TEXT = 0xFFF2EFFF;
    private static final int COLOR_SUB = 0xFF8A86A0;

    private FrameLayout root;
    private StarsView starsView;
    private TextView bannerButton;
    private TextView stickerButton;

    private final HashMap<String, ArrayList<ChoiceEntry>> choiceGroups = new HashMap<>();
    private final HashMap<String, IntGetter> choiceGetters = new HashMap<>();

    private float density;

    private int dp(float value) {
        return Math.round(value * density);
    }

    private interface BooleanListener {
        void onChanged(boolean value);
    }

    private interface IntListener {
        void onChanged(int value);
    }

    private interface IntGetter {
        int get();
    }

    private interface IntSetter {
        void set(int value);
    }

    private static class ChoiceEntry {
        final ChoiceDot dot;
        final int value;

        ChoiceEntry(ChoiceDot dot, int value) {
            this.dot = dot;
            this.value = value;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        density = getResources().getDisplayMetrics().density;

        final Window window = getWindow();
        window.setStatusBarColor(COLOR_BG);
        window.setNavigationBarColor(COLOR_BG);
        window.getDecorView().setSystemUiVisibility(0);

        root = new FrameLayout(this);
        root.setBackgroundColor(COLOR_BG);

        starsView = new StarsView(this);
        root.addView(starsView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        final LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(28), dp(20), dp(32));
        scroll.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        buildHeader(content);
        buildAppearance(content);
        buildChatStyle(content);
        buildChatBackground(content);
        buildProfile(content);
        buildGhost(content);
        buildChats(content);
        buildFooter(content);

        setContentView(root);
    }

    // ---------------------------------------------------------------- sections

    private void buildHeader(LinearLayout content) {
        final TextView title = new TextView(this);
        title.setText("WGram");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(title);

        final TextView subtitle = new TextView(this);
        subtitle.setText("кастомная сборка · оформление и призрак");
        subtitle.setTextColor(COLOR_SUB);
        subtitle.setTextSize(13);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        content.addView(subtitle, lp);
    }

    private void buildAppearance(LinearLayout content) {
        addSectionTitle(content, "ОФОРМЛЕНИЕ");
        final LinearLayout card = addCard(content);

        addSwitch(card, "Чёрная тема",
                "Весь интерфейс в чёрном, акцент — из палитры",
                MyModSettings.darkAlways(), checked -> {
                    MyModSettings.setDarkAlways(checked);
                    if (checked) {
                        forceNightTheme();
                        toast("Чёрная тема включена");
                    }
                    applyThemeNow();
                });

        addSwatchTitle(card, "Акцент", "Цвет кнопок, ссылок и счётчиков");
        card.addView(new SwatchView(MyModSettings.ACCENT_COLORS, MyModSettings.ACCENT_NAMES,
                MyModSettings::accentColor, value -> {
                    MyModSettings.setAccentColor(value);
                    applyThemeNow();
                }, false), swatchParams());

        addSwatchTitle(card, "Входящие пузыри", null);
        card.addView(new SwatchView(MyModSettings.BUBBLE_IN_COLORS, MyModSettings.BUBBLE_IN_NAMES,
                MyModSettings::bubbleInColor, value -> {
                    MyModSettings.setBubbleInColor(value);
                    applyThemeNow();
                }, false), swatchParams());

        addSwatchTitle(card, "Исходящие пузыри", null);
        card.addView(new SwatchView(MyModSettings.BUBBLE_OUT_COLORS, MyModSettings.BUBBLE_OUT_NAMES,
                MyModSettings::bubbleOutColor, value -> {
                    MyModSettings.setBubbleOutColor(value);
                    applyThemeNow();
                }, false), swatchParams());
    }

    private void buildChatStyle(LinearLayout content) {
        addSectionTitle(content, "СТИЛЬ ЧАТОВ");
        final LinearLayout card = addCard(content);

        addSwitch(card, "Звёздное небо",
                "Звёзды на экранах чатов и списка",
                MyModSettings.starsEnabled(), checked -> {
                    MyModSettings.setStarsEnabled(checked);
                    refreshGroup("style");
                    starsView.invalidate();
                });

        addSeek(card, "Яркость звёзд", MyModSettings.starsAlpha(), 0, 300, value -> {
            MyModSettings.setStarsAlpha(value);
            starsView.invalidate();
        });

        addSeek(card, "Плотность звёзд", MyModSettings.starsDensity(), 0, 300, value -> {
            MyModSettings.setStarsDensity(value);
            starsView.invalidate();
        });

        addSwatchTitle(card, "Цвет звёзд", "Оттенок свечения и лучей");
        card.addView(new SwatchView(MyModSettings.STAR_COLORS, MyModSettings.STAR_COLOR_NAMES,
                MyModSettings::starsColor, value -> {
                    MyModSettings.setStarsColor(value);
                    starsView.invalidate();
                }, false), swatchParams());
    }

    private void buildChatBackground(LinearLayout content) {
        addSectionTitle(content, "ФОН ЧАТА");
        final LinearLayout card = addCard(content);

        final TextView hint = new TextView(this);
        hint.setText("Своя картинка за сообщениями, двигается с прокруткой");
        hint.setTextColor(COLOR_SUB);
        hint.setTextSize(13);
        card.addView(hint);

        final TextView pick = new TextView(this);
        pick.setText(MyModSettings.hasChatBg() ? "Заменить фон" : "Выбрать фон");
        styleButton(pick);
        pick.setOnClickListener(v -> pickImage(REQUEST_PICK_CHATBG));
        LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pickLp.topMargin = dp(12);
        card.addView(pick, pickLp);

        final TextView remove = new TextView(this);
        remove.setText("Убрать фон");
        remove.setTextSize(14);
        remove.setGravity(Gravity.CENTER);
        remove.setTextColor(COLOR_SUB);
        remove.setPadding(dp(16), dp(10), dp(16), dp(10));
        remove.setOnClickListener(v -> {
            MyModSettings.setChatBgPath(null);
            pick.setText("Выбрать фон");
            toast("Фон убран");
        });
        card.addView(remove);

        addSeek(card, "Затемнение фона", MyModSettings.chatBgDim(), 0, 100, MyModSettings::setChatBgDim);
    }

    private void buildProfile(LinearLayout content) {
        addSectionTitle(content, "ПРОФИЛЬ");
        final LinearLayout card = addCard(content);

        addSwatchTitle(card, "Цвет профиля", "Фон, шапка и кнопки на экране профиля");
        card.addView(new SwatchView(MyModSettings.PROFILE_COLORS, MyModSettings.PROFILE_COLOR_NAMES,
                MyModSettings::profileColor, MyModSettings::setProfileColor, true), swatchParams());

        addSwatchTitle(card, "Обводка аватарки", "Кольцо вокруг фото профиля");
        addChoice(card, "ring", MyModSettings.RING_OFF, "Без обводки", "Чистая аватарка",
                MyModSettings::profileRingStyle, MyModSettings::setProfileRingStyle, null);
        addChoice(card, "ring", MyModSettings.RING_THIN, "Тонкая", "Одна аккуратная линия",
                MyModSettings::profileRingStyle, MyModSettings::setProfileRingStyle, null);
        addChoice(card, "ring", MyModSettings.RING_DOUBLE, "Двойная", "Линия и внутреннее кольцо",
                MyModSettings::profileRingStyle, MyModSettings::setProfileRingStyle, null);
        addChoice(card, "ring", MyModSettings.RING_GRADIENT, "Градиент", "Перелив цвета по кругу",
                MyModSettings::profileRingStyle, MyModSettings::setProfileRingStyle, null);
        addChoice(card, "ring", MyModSettings.RING_DASHED, "Пунктир", "Ритмичный штрих",
                MyModSettings::profileRingStyle, MyModSettings::setProfileRingStyle, null);
        addChoice(card, "ring", MyModSettings.RING_GLOW, "Свечение", "Мягкий свет вокруг фото",
                MyModSettings::profileRingStyle, MyModSettings::setProfileRingStyle, null);

        addSwatchTitle(card, "Цвет обводки", "«Авто» берёт цвет акцента");
        card.addView(new SwatchView(MyModSettings.RING_COLORS, MyModSettings.RING_COLOR_NAMES,
                MyModSettings::profileRingColor, MyModSettings::setProfileRingColor, true), swatchParams());

        addSwatchTitle(card, "Узор шапки", "Декор на экране профиля");
        for (int i = 0; i < MyModSettings.PATTERN_NAMES.length; i++) {
            addChoice(card, "pattern", i, MyModSettings.PATTERN_NAMES[i],
                    i == 0 ? "Только цвет профиля" : "Рисуется поверх шапки",
                    MyModSettings::profilePattern, MyModSettings::setProfilePattern, null);
        }

        addSwatchTitle(card, "Цвет узора", "«Авто» берёт цвет звёзд");
        card.addView(new SwatchView(MyModSettings.STAR_COLORS, MyModSettings.STAR_COLOR_NAMES,
                MyModSettings::patternColor, MyModSettings::setPatternColor, true), swatchParams());

        addSwatchTitle(card, "Фото за аватаркой", "Любая картинка — баннер в шапке профиля");
        bannerButton = new TextView(this);
        styleButton(bannerButton);
        bannerButton.setOnClickListener(v -> pickImage(REQUEST_PICK_BANNER));
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bannerLp.topMargin = dp(12);
        card.addView(bannerButton, bannerLp);
        updateBannerButton();

        final TextView removeBanner = new TextView(this);
        removeBanner.setText("Убрать фото");
        removeBanner.setTextSize(14);
        removeBanner.setGravity(Gravity.CENTER);
        removeBanner.setTextColor(COLOR_SUB);
        removeBanner.setPadding(dp(16), dp(10), dp(16), dp(10));
        removeBanner.setOnClickListener(v -> {
            MyModSettings.setBannerPath(null);
            updateBannerButton();
            toast("Фото убрано");
        });
        card.addView(removeBanner);

        addSwatchTitle(card, "Стикер в профиле", "Картинка с прозрачным фоном рядом с описанием");
        stickerButton = new TextView(this);
        styleButton(stickerButton);
        stickerButton.setOnClickListener(v -> pickImage(REQUEST_PICK_STICKER));
        LinearLayout.LayoutParams stickerLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stickerLp.topMargin = dp(12);
        card.addView(stickerButton, stickerLp);
        updateStickerButton();

        final TextView removeSticker = new TextView(this);
        removeSticker.setText("Убрать стикер");
        removeSticker.setTextSize(14);
        removeSticker.setGravity(Gravity.CENTER);
        removeSticker.setTextColor(COLOR_SUB);
        removeSticker.setPadding(dp(16), dp(10), dp(16), dp(10));
        removeSticker.setOnClickListener(v -> {
            MyModSettings.setProfileStickerPath(null);
            updateStickerButton();
            toast("Стикер убран");
        });
        card.addView(removeSticker);
    }

    private void buildGhost(LinearLayout content) {
        addSectionTitle(content, "ПРИЗРАК");
        final LinearLayout card = addCard(content);

        addSwitch(card, "Не показывать, что я в сети",
                "Онлайн не отправляется, пока экран открыт",
                MyModSettings.ghostOnline(), MyModSettings::setGhostOnline);

        addSwitch(card, "Не показывать «печатает…»",
                "Собеседник не видит, что вы набираете текст",
                MyModSettings.ghostTyping(), MyModSettings::setGhostTyping);

        addSwitch(card, "Не показывать «прочитано»",
                "Чат открывается, но галочки у собеседника не синеют",
                MyModSettings.ghostRead(), MyModSettings::setGhostRead);

        addSwitch(card, "Показывать удалённые сообщения",
                "Удалённые собеседником сообщения остаются в чате с пометкой",
                MyModSettings.ghostDeleted(), MyModSettings::setGhostDeleted);
    }

    private void buildChats(LinearLayout content) {
        addSectionTitle(content, "ЧАТЫ");
        final LinearLayout card = addCard(content);

        final TextView pinTitle = new TextView(this);
        pinTitle.setText("PIN для заблокированных чатов");
        pinTitle.setTextColor(COLOR_TEXT);
        pinTitle.setTextSize(16);
        card.addView(pinTitle);

        final TextView pinHint = new TextView(this);
        pinHint.setText(MyModLock.hasPin()
                ? "PIN задан. Блокировка включается в меню профиля чата."
                : "Задайте PIN, затем блокируйте чаты из меню профиля.");
        pinHint.setTextColor(COLOR_SUB);
        pinHint.setTextSize(12.5f);
        pinHint.setLineSpacing(dp(1), 1f);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = dp(2);
        card.addView(pinHint, hintLp);

        final TextView setPin = new TextView(this);
        setPin.setText(MyModLock.hasPin() ? "Сменить PIN" : "Задать PIN");
        styleButton(setPin);
        setPin.setOnClickListener(v -> showPinDialog());
        LinearLayout.LayoutParams setPinLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        setPinLp.topMargin = dp(12);
        card.addView(setPin, setPinLp);

        final TextView clearLocks = new TextView(this);
        clearLocks.setText("Снять все блокировки");
        clearLocks.setTextSize(14);
        clearLocks.setGravity(Gravity.CENTER);
        clearLocks.setTextColor(COLOR_SUB);
        clearLocks.setPadding(dp(16), dp(10), dp(16), dp(10));
        clearLocks.setOnClickListener(v -> {
            MyModSettings.setLockedChats("");
            toast("Блокировки сняты");
        });
        card.addView(clearLocks);

        final TextView stats = new TextView(this);
        stats.setText("Статистика сообщений");
        stats.setTextColor(COLOR_TEXT);
        stats.setTextSize(16);
        stats.setPadding(0, dp(16), 0, dp(4));
        stats.setOnClickListener(v -> startActivity(new Intent(this, MyModStatsActivity.class)));
        card.addView(stats);

        final TextView statsHint = new TextView(this);
        statsHint.setText("Сколько написано, когда и в каких чатах");
        statsHint.setTextColor(COLOR_SUB);
        statsHint.setTextSize(12.5f);
        statsHint.setOnClickListener(v -> startActivity(new Intent(this, MyModStatsActivity.class)));
        card.addView(statsHint);
    }

    private void buildFooter(LinearLayout content) {
        final TextView footer = new TextView(this);
        footer.setText("Настройки применяются сразу. Смена палитры перезагружает тему на месте; если экран мигнул — это нормально.");
        footer.setTextColor(0xFF5F5B73);
        footer.setTextSize(12);
        footer.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(20);
        content.addView(footer, lp);
    }

    // ---------------------------------------------------------------- helpers

    private void addSectionTitle(LinearLayout content, String text) {
        final TextView title = new TextView(this);
        title.setText(text);
        title.setTextColor(0xFF6E6A85);
        title.setTextSize(11);
        title.setLetterSpacing(0.18f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(24);
        lp.bottomMargin = dp(8);
        content.addView(title, lp);
    }

    private LinearLayout addCard(LinearLayout content) {
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        final GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), COLOR_STROKE);
        card.setBackground(bg);
        content.addView(card, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private void addSwitch(LinearLayout card, String title, String subtitle, boolean checked, BooleanListener listener) {
        final LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(10);
        rowLp.bottomMargin = dp(10);
        card.addView(row, rowLp);

        final LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(COLOR_TEXT);
        titleView.setTextSize(16);
        texts.addView(titleView);

        final TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(COLOR_SUB);
        subtitleView.setTextSize(12.5f);
        subtitleView.setLineSpacing(dp(1), 1f);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = dp(2);
        texts.addView(subtitleView, subtitleLp);

        final Switch toggle = new Switch(this);
        toggle.setChecked(checked);
        toggle.setText("");
        toggle.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{MyModSettings.accentColor(), 0xFF3A3550}));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onChanged(isChecked));
        row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void addChoice(LinearLayout card, String group, int value, String title, String subtitle,
                           IntGetter getter, IntSetter setter, Runnable after) {
        final LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(12), 0, dp(12));
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(COLOR_TEXT);
        titleView.setTextSize(16);
        texts.addView(titleView);

        final TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(COLOR_SUB);
        subtitleView.setTextSize(12.5f);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = dp(2);
        texts.addView(subtitleView, subtitleLp);

        final ChoiceDot dot = new ChoiceDot(this);
        row.addView(dot, new LinearLayout.LayoutParams(dp(24), dp(24)));

        ArrayList<ChoiceEntry> entries = choiceGroups.get(group);
        if (entries == null) {
            entries = new ArrayList<>();
            choiceGroups.put(group, entries);
        }
        entries.add(new ChoiceEntry(dot, value));
        choiceGetters.put(group, getter);

        row.setOnClickListener(v -> {
            setter.set(value);
            refreshGroup(group);
            if (after != null) {
                after.run();
            }
        });
        dot.setChecked(getter.get() == value);
    }

    private void refreshGroup(String group) {
        final ArrayList<ChoiceEntry> entries = choiceGroups.get(group);
        final IntGetter getter = choiceGetters.get(group);
        if (entries == null || getter == null) {
            return;
        }
        final int value = getter.get();
        for (ChoiceEntry entry : entries) {
            entry.dot.setChecked(entry.value == value);
        }
    }

    private void addSwatchTitle(LinearLayout card, String title, String hint) {
        final TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(COLOR_TEXT);
        titleView.setTextSize(15);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(16);
        card.addView(titleView, titleLp);
        if (hint != null) {
            final TextView hintView = new TextView(this);
            hintView.setText(hint);
            hintView.setTextColor(COLOR_SUB);
            hintView.setTextSize(12);
            LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hintLp.topMargin = dp(2);
            card.addView(hintView, hintLp);
        }
    }

    private LinearLayout.LayoutParams swatchParams() {
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.topMargin = dp(8);
        return lp;
    }

    private void addSeek(LinearLayout card, String title, int value, int min, int max, IntListener listener) {
        final TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(COLOR_TEXT);
        titleView.setTextSize(15);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(14);
        card.addView(titleView, titleLp);

        final SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(max - min);
        seekBar.setProgress(Math.max(0, Math.min(max - min, value - min)));
        seekBar.setProgressTintList(ColorStateList.valueOf(MyModSettings.accentColor()));
        seekBar.setThumbTintList(ColorStateList.valueOf(MyModSettings.accentColor()));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    listener.onChanged(min + progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
        card.addView(seekBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38)));
    }

    private void styleButton(TextView button) {
        button.setTextSize(15);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(COLOR_TEXT);
        button.setPadding(dp(16), dp(12), dp(16), dp(12));
        final GradientDrawable bg = new GradientDrawable();
        bg.setColor(MyModSettings.ACCENT_DARK);
        bg.setCornerRadius(dp(14));
        button.setBackground(bg);
    }

    private void updateBannerButton() {
        if (bannerButton != null) {
            bannerButton.setText(MyModSettings.hasBanner() ? "Заменить фото" : "Выбрать фото");
        }
    }

    private void updateStickerButton() {
        if (stickerButton != null) {
            stickerButton.setText(MyModSettings.hasProfileSticker() ? "Заменить стикер" : "Выбрать стикер");
        }
    }

    private void pickImage(int requestCode) {
        try {
            final Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, requestCode);
        } catch (Throwable e) {
            FileLog.e(e);
            toast("Галерея недоступна");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        if (requestCode == REQUEST_PICK_BANNER) {
            saveImage(data.getData(), "mymod_banner.jpg", path -> {
                MyModSettings.setBannerPath(path);
                updateBannerButton();
                toast("Фото сохранено");
            });
        } else if (requestCode == REQUEST_PICK_STICKER) {
            saveImage(data.getData(), "mymod_sticker.png", path -> {
                MyModSettings.setProfileStickerPath(path);
                updateStickerButton();
                toast("Стикер сохранён");
            });
        } else if (requestCode == REQUEST_PICK_CHATBG) {
            saveImage(data.getData(), "mymod_chatbg.jpg", path -> {
                MyModSettings.setChatBgPath(path);
                toast("Фон сохранён");
            });
        }
    }

    private interface PathListener {
        void onSaved(String path);
    }

    private void saveImage(Uri uri, String fileName, PathListener listener) {
        InputStream input = null;
        FileOutputStream output = null;
        try {
            input = getContentResolver().openInputStream(uri);
            if (input == null) {
                toast("Не удалось открыть картинку");
                return;
            }
            final File file = new File(ApplicationLoader.getFilesDirFixed(), fileName);
            output = new FileOutputStream(file);
            final byte[] buffer = new byte[16384];
            int read;
            while ((read = input.read(buffer)) > 0) {
                output.write(buffer, 0, read);
            }
            output.flush();
            listener.onSaved(file.getAbsolutePath());
        } catch (Throwable e) {
            FileLog.e(e);
            toast("Не удалось сохранить картинку");
        } finally {
            try {
                if (input != null) {
                    input.close();
                }
            } catch (Throwable ignore) {
            }
            try {
                if (output != null) {
                    output.close();
                }
            } catch (Throwable ignore) {
            }
        }
    }

    private void showPinDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        input.setHint(MyModLock.hasPin() ? "Новый PIN (4–8 цифр)" : "PIN (4–8 цифр)");
        input.setTextColor(COLOR_TEXT);
        input.setHintTextColor(COLOR_SUB);
        input.setPadding(dp(20), dp(10), dp(20), dp(10));

        new AlertDialog.Builder(this)
                .setTitle("PIN для чатов")
                .setView(input)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    final String pin = input.getText().toString().trim();
                    if (pin.length() < 4) {
                        toast("PIN слишком короткий");
                        return;
                    }
                    MyModLock.setPin(pin);
                    toast("PIN сохранён");
                    recreate();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void applyThemeNow() {
        try {
            Theme.applyTheme(Theme.getCurrentTheme());
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    private void forceNightTheme() {
        try {
            final android.content.SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", MODE_PRIVATE);
            preferences.edit()
                    .putString("theme", "Night")
                    .putString("nighttheme", "Night")
                    .putInt("selectedAutoNightType", Theme.AUTO_NIGHT_TYPE_NONE)
                    .apply();
        } catch (Throwable e) {
            FileLog.e(e);
        }
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    // ---------------------------------------------------------------- custom views

    private class StarsView extends View {
        StarsView(android.content.Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            MyModDecor.draw(canvas, getWidth(), 0, getHeight(), 5, 0);
        }
    }

    private class ChoiceDot extends View {
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean checked;

        ChoiceDot(android.content.Context context) {
            super(context);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(dp(1.6f));
        }

        void setChecked(boolean value) {
            if (checked != value) {
                checked = value;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final float cx = getWidth() / 2f;
            final float cy = getHeight() / 2f;
            final float r = Math.min(getWidth(), getHeight()) / 2f - dp(1.5f);
            ring.setColor(checked ? MyModSettings.accentColor() : 0xFF3A3550);
            canvas.drawCircle(cx, cy, r, ring);
            if (checked) {
                fill.setColor(MyModSettings.accentColor());
                canvas.drawCircle(cx, cy, r * 0.52f, fill);
            }
        }
    }

    private class SwatchView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int[] colors;
        private final String[] names;
        private final IntGetter getter;
        private final IntSetter setter;
        private final boolean autoAllowed;

        SwatchView(int[] colors, String[] names, IntGetter getter, IntSetter setter, boolean autoAllowed) {
            super(MyModSettingsActivity.this);
            this.colors = colors;
            this.names = names;
            this.getter = getter;
            this.setter = setter;
            this.autoAllowed = autoAllowed;
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(dp(2));
        }

        private float radius() {
            return Math.min(dp(15), getHeight() / 2f - dp(7));
        }

        private float centerX(int index) {
            final int count = colors.length;
            return (getWidth() - dp(8)) * (index + 0.5f) / count + dp(4);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int count = colors.length;
            final float cy = getHeight() / 2f;
            final float r = radius();
            final int selected = getter.get();
            for (int i = 0; i < count; i++) {
                final int color = colors[i];
                final float cx = centerX(i);
                if (autoAllowed && color == 0) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1.5f));
                    paint.setColor(0xFF6E6A85);
                    canvas.drawCircle(cx, cy, r, paint);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(MyModSettings.accentColor());
                    canvas.drawCircle(cx, cy, r * 0.45f, paint);
                } else {
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(color);
                    canvas.drawCircle(cx, cy, r, paint);
                }
                if (selected == color) {
                    ring.setColor(COLOR_TEXT);
                    canvas.drawCircle(cx, cy, r + dp(3.5f), ring);
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                final int count = colors.length;
                for (int i = 0; i < count; i++) {
                    if (Math.abs(event.getX() - centerX(i)) <= getWidth() / (float) count / 2f) {
                        setter.set(colors[i]);
                        invalidate();
                        toast(names[i]);
                        return true;
                    }
                }
            }
            return true;
        }
    }
}
