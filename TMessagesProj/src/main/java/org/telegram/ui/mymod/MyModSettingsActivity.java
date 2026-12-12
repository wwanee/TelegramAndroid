package org.telegram.ui.mymod;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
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

/**
 * MyMod settings screen: appearance, profile banner and ghost mode.
 */
public class MyModSettingsActivity extends Activity {

    private static final int REQUEST_PICK_BANNER = 9001;

    private static final int COLOR_BG = 0xFF000000;
    private static final int COLOR_CARD = 0xFF0C0A13;
    private static final int COLOR_STROKE = 0xFF1E1A2C;
    private static final int COLOR_TEXT = 0xFFF2EFFF;
    private static final int COLOR_SUB = 0xFF8A86A0;

    private FrameLayout root;
    private StarsView starsView;
    private TextView bannerButton;
    private SwatchView swatches;

    private float density;

    private int dp(float value) {
        return Math.round(value * density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        density = getResources().getDisplayMetrics().density;

        Window window = getWindow();
        window.setStatusBarColor(COLOR_BG);
        window.setNavigationBarColor(COLOR_BG);
        window.getDecorView().setSystemUiVisibility(0);

        root = new FrameLayout(this);
        root.setBackgroundColor(COLOR_BG);

        starsView = new StarsView(this);
        root.addView(starsView, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(28), dp(20), dp(32));
        scroll.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        buildHeader(content);
        buildAppearance(content);
        buildProfile(content);
        buildGhost(content);
        buildFooter(content);

        setContentView(root);
    }

    // ---------------------------------------------------------------- sections

    private void buildHeader(LinearLayout content) {
        TextView title = new TextView(this);
        title.setText("WGram");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(30);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        content.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("кастомная сборка · оформление и призрак");
        subtitle.setTextColor(COLOR_SUB);
        subtitle.setTextSize(13);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        content.addView(subtitle, lp);
    }

    private void buildAppearance(LinearLayout content) {
        addSectionTitle(content, "ОФОРМЛЕНИЕ");

        LinearLayout card = addCard(content);

        addSwitch(card, "Чёрная тема",
                "Весь интерфейс в чёрном, акцент — фиолетовый",
                MyModSettings.darkAlways(), checked -> {
                    MyModSettings.setDarkAlways(checked);
                    if (checked) {
                        forceNightTheme();
                        toast("Чёрная тема включена, перезапустите приложение");
                    } else {
                        toast("Тема вернётся к стандартной после перезапуска");
                    }
                });

        addSwitch(card, "Звёзды",
                "Звёздное небо на экранах",
                MyModSettings.starsEnabled(), checked -> {
                    MyModSettings.setStarsEnabled(checked);
                    starsView.invalidate();
                });

        addSeek(card, "Яркость звёзд", MyModSettings.starsAlpha(), 0, 200, value -> {
            MyModSettings.setStarsAlpha(value);
            starsView.invalidate();
        });

        addSeek(card, "Плотность звёзд", MyModSettings.starsDensity(), 0, 200, value -> {
            MyModSettings.setStarsDensity(value);
            starsView.invalidate();
        });
    }

    private void buildProfile(LinearLayout content) {
        addSectionTitle(content, "ПРОФИЛЬ");

        LinearLayout card = addCard(content);

        TextView label = new TextView(this);
        label.setText("Цвет профиля");
        label.setTextColor(COLOR_TEXT);
        label.setTextSize(16);
        card.addView(label);

        TextView hint = new TextView(this);
        hint.setText("Меняет фон, шапку и кнопки на экране профиля");
        hint.setTextColor(COLOR_SUB);
        hint.setTextSize(13);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = dp(2);
        card.addView(hint, hintLp);

        swatches = new SwatchView(this);
        LinearLayout.LayoutParams swatchLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        swatchLp.topMargin = dp(12);
        card.addView(swatches, swatchLp);

        TextView bannerLabel = new TextView(this);
        bannerLabel.setText("Фото за аватаркой");
        bannerLabel.setTextColor(COLOR_TEXT);
        bannerLabel.setTextSize(16);
        LinearLayout.LayoutParams bannerLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bannerLp.topMargin = dp(18);
        card.addView(bannerLabel, bannerLp);

        TextView bannerHint = new TextView(this);
        bannerHint.setText("Любая картинка из галереи — баннер в шапке профиля");
        bannerHint.setTextColor(COLOR_SUB);
        bannerHint.setTextSize(13);
        LinearLayout.LayoutParams bannerHintLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bannerHintLp.topMargin = dp(2);
        card.addView(bannerHint, bannerHintLp);

        bannerButton = new TextView(this);
        bannerButton.setTextSize(15);
        bannerButton.setGravity(Gravity.CENTER);
        bannerButton.setTextColor(COLOR_TEXT);
        bannerButton.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(MyModSettings.ACCENT_DARK);
        buttonBg.setCornerRadius(dp(14));
        bannerButton.setBackground(buttonBg);
        bannerButton.setOnClickListener(v -> pickBanner());
        LinearLayout.LayoutParams buttonLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonLp.topMargin = dp(12);
        card.addView(bannerButton, buttonLp);
        updateBannerButton();

        TextView removeButton = new TextView(this);
        removeButton.setText("Убрать фото");
        removeButton.setTextSize(14);
        removeButton.setGravity(Gravity.CENTER);
        removeButton.setTextColor(COLOR_SUB);
        removeButton.setPadding(dp(16), dp(10), dp(16), dp(10));
        removeButton.setOnClickListener(v -> {
            MyModSettings.setBannerPath(null);
            updateBannerButton();
            toast("Фото убрано");
        });
        LinearLayout.LayoutParams removeLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        removeLp.topMargin = dp(4);
        card.addView(removeButton, removeLp);
    }

    private void buildGhost(LinearLayout content) {
        addSectionTitle(content, "ПРИЗРАК");

        LinearLayout card = addCard(content);

        addSwitch(card, "Не показывать, что я в сети",
                "Онлайн не отправляется, пока экран открыт",
                MyModSettings.ghostOnline(), MyModSettings::setGhostOnline);

        addSwitch(card, "Показывать удалённые сообщения",
                "Удалённые собеседником сообщения остаются в чате с пометкой",
                MyModSettings.ghostDeleted(), MyModSettings::setGhostDeleted);
    }

    private void buildFooter(LinearLayout content) {
        TextView footer = new TextView(this);
        footer.setText("Удалённые собеседником сообщения остаются в истории на этом устройстве. Настройки применяются сразу.");
        footer.setTextColor(0xFF5F5B73);
        footer.setTextSize(12);
        footer.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(20);
        content.addView(footer, lp);
    }

    // ---------------------------------------------------------------- helpers

    private void addSectionTitle(LinearLayout content, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextColor(0xFF6E6A85);
        title.setTextSize(11);
        title.setLetterSpacing(0.18f);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(24);
        lp.bottomMargin = dp(8);
        content.addView(title, lp);
    }

    private LinearLayout addCard(LinearLayout content) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), COLOR_STROKE);
        card.setBackground(bg);
        content.addView(card, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private interface BooleanListener {
        void onChanged(boolean value);
    }

    private void addSwitch(LinearLayout card, String title, String subtitle, boolean checked, BooleanListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(10);
        rowLp.bottomMargin = dp(10);
        card.addView(row, rowLp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(texts, textsLp);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(COLOR_TEXT);
        titleView.setTextSize(16);
        texts.addView(titleView);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(COLOR_SUB);
        subtitleView.setTextSize(12.5f);
        subtitleView.setLineSpacing(dp(1), 1f);
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleLp.topMargin = dp(2);
        texts.addView(subtitleView, subtitleLp);

        Switch toggle = new Switch(this);
        toggle.setChecked(checked);
        toggle.setText("");
        toggle.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{MyModSettings.ACCENT, 0xFF3A3550}));
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> listener.onChanged(isChecked));
        row.addView(toggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private interface IntListener {
        void onChanged(int value);
    }

    private void addSeek(LinearLayout card, String title, int value, int min, int max, IntListener listener) {
        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(COLOR_TEXT);
        titleView.setTextSize(15);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(14);
        card.addView(titleView, titleLp);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(max - min);
        seekBar.setProgress(Math.max(0, Math.min(max - min, value - min)));
        seekBar.setProgressTintList(ColorStateList.valueOf(MyModSettings.ACCENT));
        seekBar.setThumbTintList(ColorStateList.valueOf(MyModSettings.ACCENT));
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

    private void updateBannerButton() {
        if (bannerButton == null) {
            return;
        }
        bannerButton.setText(MyModSettings.hasBanner() ? "Заменить фото" : "Выбрать фото");
    }

    private void pickBanner() {
        try {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(intent, REQUEST_PICK_BANNER);
        } catch (Throwable e) {
            FileLog.e(e);
            toast("Галерея недоступна");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_BANNER && resultCode == RESULT_OK && data != null && data.getData() != null) {
            saveBanner(data.getData());
        }
    }

    private void saveBanner(Uri uri) {
        InputStream input = null;
        FileOutputStream output = null;
        try {
            input = getContentResolver().openInputStream(uri);
            if (input == null) {
                toast("Не удалось открыть фото");
                return;
            }
            File file = new File(ApplicationLoader.getFilesDirFixed(), "mymod_banner.jpg");
            output = new FileOutputStream(file);
            byte[] buffer = new byte[16384];
            int read;
            while ((read = input.read(buffer)) > 0) {
                output.write(buffer, 0, read);
            }
            output.flush();
            MyModSettings.setBannerPath(file.getAbsolutePath());
            updateBannerButton();
            toast("Фото сохранено");
        } catch (Throwable e) {
            FileLog.e(e);
            toast("Не удалось сохранить фото");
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

    private void forceNightTheme() {
        try {
            android.content.SharedPreferences preferences = ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", MODE_PRIVATE);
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
            MyModStars.draw(canvas, getWidth(), 0, getHeight(), 5);
        }
    }

    private class SwatchView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);

        SwatchView(android.content.Context context) {
            super(context);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(dp(2));
        }

        private float radius() {
            return Math.min(dp(18), getHeight() / 2f - dp(6));
        }

        private float centerX(int index) {
            final int count = MyModSettings.PROFILE_COLORS.length;
            return (getWidth() - dp(8)) * (index + 0.5f) / count + dp(4);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int count = MyModSettings.PROFILE_COLORS.length;
            final float cy = getHeight() / 2f;
            final float r = radius();
            for (int i = 0; i < count; i++) {
                final int color = MyModSettings.PROFILE_COLORS[i];
                final float cx = centerX(i);
                if (color == 0) {
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(dp(1.5f));
                    paint.setColor(0xFF6E6A85);
                    canvas.drawCircle(cx, cy, r, paint);
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(0xFF2A2638);
                    canvas.drawCircle(cx, cy, r * 0.45f, paint);
                } else {
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(color);
                    canvas.drawCircle(cx, cy, r, paint);
                }
                if (MyModSettings.profileColor() == color) {
                    ring.setColor(COLOR_TEXT);
                    canvas.drawCircle(cx, cy, r + dp(3.5f), ring);
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                final int count = MyModSettings.PROFILE_COLORS.length;
                for (int i = 0; i < count; i++) {
                    if (Math.abs(event.getX() - centerX(i)) <= getWidth() / (float) count / 2f) {
                        MyModSettings.setProfileColor(MyModSettings.PROFILE_COLORS[i]);
                        invalidate();
                        toast("Цвет профиля: " + MyModSettings.PROFILE_COLOR_NAMES[i]);
                        return true;
                    }
                }
            }
            return true;
        }
    }
}
