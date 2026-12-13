package org.telegram.ui.mymod;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.SQLite.SQLiteCursor;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ChatObject;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.MessagesStorage;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

/**
 * Local statistics: how much is written, when, and where.
 */
public class MyModStatsActivity extends Activity {

    private static final int COLOR_BG = 0xFF000000;
    private static final int COLOR_CARD = 0xFF0C0A13;
    private static final int COLOR_STROKE = 0xFF1E1A2C;
    private static final int COLOR_TEXT = 0xFFF2EFFF;
    private static final int COLOR_SUB = 0xFF8A86A0;

    private float density;

    private TextView totalValue;
    private TextView outValue;
    private TextView weekValue;
    private TextView todayValue;
    private DailyChart chart;
    private LinearLayout topList;
    private TextView loading;

    private int dp(float value) {
        return Math.round(value * density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        density = getResources().getDisplayMetrics().density;

        final Window window = getWindow();
        window.setStatusBarColor(COLOR_BG);
        window.setNavigationBarColor(COLOR_BG);

        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(COLOR_BG);

        final ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        final LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(28), dp(20), dp(32));
        scroll.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final TextView title = new TextView(this);
        title.setText("Статистика");
        title.setTextColor(COLOR_TEXT);
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        content.addView(title);

        final TextView subtitle = new TextView(this);
        subtitle.setText("посчитано по локальной базе сообщений");
        subtitle.setTextColor(COLOR_SUB);
        subtitle.setTextSize(13);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        content.addView(subtitle, lp);

        addSectionTitle(content, "ВСЕГО");

        final LinearLayout numbers = new LinearLayout(this);
        numbers.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams numbersLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        numbersLp.topMargin = dp(10);
        content.addView(numbers, numbersLp);

        totalValue = addNumberCard(numbers, "сообщений");
        outValue = addNumberCard(numbers, "отправлено");
        weekValue = addNumberCard(numbers, "за 7 дней");
        todayValue = addNumberCard(numbers, "сегодня");

        addSectionTitle(content, "ПО ДНЯМ");
        chart = new DailyChart(this);
        final LinearLayout chartCard = addCard(content);
        chartCard.addView(chart, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));

        addSectionTitle(content, "ТОП ЧАТОВ");
        final LinearLayout topCard = addCard(content);
        topList = new LinearLayout(this);
        topList.setOrientation(LinearLayout.VERTICAL);
        topCard.addView(topList);

        loading = new TextView(this);
        loading.setText("Считаю…");
        loading.setTextColor(COLOR_SUB);
        loading.setTextSize(14);
        LinearLayout.LayoutParams loadingLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        loadingLp.topMargin = dp(24);
        content.addView(loading, loadingLp);

        setContentView(root);
        loadStats();
    }

    private void loadStats() {
        final int account = UserConfig.selectedAccount;
        final MessagesStorage storage = MessagesStorage.getInstance(account);
        final long now = System.currentTimeMillis() / 1000L;
        final long weekAgo = now - 7L * 24 * 60 * 60;
        final Calendar midnight = Calendar.getInstance();
        midnight.set(Calendar.HOUR_OF_DAY, 0);
        midnight.set(Calendar.MINUTE, 0);
        midnight.set(Calendar.SECOND, 0);
        midnight.set(Calendar.MILLISECOND, 0);
        final long todayStart = midnight.getTimeInMillis() / 1000L;

        storage.getStorageQueue().postRunnable(() -> {
            int total = 0;
            int outgoing = 0;
            int week = 0;
            int today = 0;
            final int[] days = new int[7];
            final ArrayList<String> topNames = new ArrayList<>();
            final ArrayList<Integer> topCounts = new ArrayList<>();
            try {
                final SQLiteCursor cursor = storage.getDatabase().queryFinalized("SELECT COUNT(*) FROM messages_v2");
                if (cursor.next()) {
                    total = cursor.intValue(0);
                }
                cursor.dispose();

                final SQLiteCursor out = storage.getDatabase().queryFinalized("SELECT COUNT(*) FROM messages_v2 WHERE out = 1");
                if (out.next()) {
                    outgoing = out.intValue(0);
                }
                out.dispose();

                final SQLiteCursor weekCursor = storage.getDatabase().queryFinalized("SELECT COUNT(*) FROM messages_v2 WHERE date >= " + weekAgo);
                if (weekCursor.next()) {
                    week = weekCursor.intValue(0);
                }
                weekCursor.dispose();

                final SQLiteCursor todayCursor = storage.getDatabase().queryFinalized("SELECT COUNT(*) FROM messages_v2 WHERE date >= " + todayStart);
                if (todayCursor.next()) {
                    today = todayCursor.intValue(0);
                }
                todayCursor.dispose();

                for (int i = 0; i < 7; i++) {
                    final Calendar day = Calendar.getInstance();
                    day.setTimeInMillis(midnight.getTimeInMillis());
                    day.add(Calendar.DAY_OF_YEAR, i - 6);
                    final long from = day.getTimeInMillis() / 1000L;
                    final long to = from + 24 * 60 * 60;
                    final SQLiteCursor dayCursor = storage.getDatabase().queryFinalized(
                            "SELECT COUNT(*) FROM messages_v2 WHERE date >= " + from + " AND date < " + to);
                    if (dayCursor.next()) {
                        days[i] = dayCursor.intValue(0);
                    }
                    dayCursor.dispose();
                }

                final SQLiteCursor top = storage.getDatabase().queryFinalized(
                        "SELECT uid, COUNT(*) AS c FROM messages_v2 GROUP BY uid ORDER BY c DESC LIMIT 6");
                while (top.next()) {
                    final long did = top.longValue(0);
                    final int count = top.intValue(1);
                    if (did == 0 || count <= 0) {
                        continue;
                    }
                    String name = null;
                    final MessagesController controller = MessagesController.getInstance(account);
                    if (did > 0) {
                        final TLRPC.User user = controller.getUser(did);
                        if (user != null) {
                            name = UserObject.getUserName(user);
                        }
                    } else {
                        final TLRPC.Chat chat = controller.getChat(-did);
                        if (chat != null) {
                            name = chat.title;
                        }
                    }
                    if (name == null || name.isEmpty()) {
                        name = "Чат " + did;
                    }
                    topNames.add(name);
                    topCounts.add(count);
                }
                top.dispose();
            } catch (Throwable e) {
                FileLog.e(e);
            }

            final int fTotal = total;
            final int fOutgoing = outgoing;
            final int fWeek = week;
            final int fToday = today;
            final int[] fDays = days;
            AndroidUtilities.runOnUIThread(() -> {
                if (isFinishing()) {
                    return;
                }
                totalValue.setText(format(fTotal));
                outValue.setText(format(fOutgoing));
                weekValue.setText(format(fWeek));
                todayValue.setText(format(fToday));
                chart.setDays(fDays);
                topList.removeAllViews();
                if (topNames.isEmpty()) {
                    final TextView empty = new TextView(this);
                    empty.setText("Пока пусто");
                    empty.setTextColor(COLOR_SUB);
                    empty.setTextSize(14);
                    topList.addView(empty);
                } else {
                    for (int i = 0; i < topNames.size(); i++) {
                        final TextView row = new TextView(this);
                        row.setText(topNames.get(i));
                        row.setTextColor(COLOR_TEXT);
                        row.setTextSize(15);
                        row.setSingleLine(true);
                        row.setEllipsize(android.text.TextUtils.TruncateAt.END);
                        row.setPadding(0, dp(8), 0, dp(8));
                        final TextView count = new TextView(this);
                        count.setText(format(topCounts.get(i)));
                        count.setTextColor(MyModSettings.accentColor());
                        count.setTextSize(15);
                        count.setGravity(Gravity.END);
                        final LinearLayout line = new LinearLayout(this);
                        line.setOrientation(LinearLayout.HORIZONTAL);
                        line.setGravity(Gravity.CENTER_VERTICAL);
                        line.addView(row, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                        line.addView(count, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                        topList.addView(line);
                    }
                }
                loading.setVisibility(View.GONE);
            });
        });
    }

    private static String format(int value) {
        return String.format(Locale.US, "%,d", value).replace(',', ' ');
    }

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

    private TextView addNumberCard(LinearLayout parent, String label) {
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(6), dp(14), dp(6), dp(12));
        final GradientDrawable bg = new GradientDrawable();
        bg.setColor(COLOR_CARD);
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), COLOR_STROKE);
        card.setBackground(bg);
        final LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cardLp.setMargins(dp(3), 0, dp(3), 0);
        parent.addView(card, cardLp);

        final TextView value = new TextView(this);
        value.setText("—");
        value.setTextColor(COLOR_TEXT);
        value.setTextSize(18);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        value.setGravity(Gravity.CENTER);
        card.addView(value);

        final TextView caption = new TextView(this);
        caption.setText(label);
        caption.setTextColor(COLOR_SUB);
        caption.setTextSize(10.5f);
        caption.setGravity(Gravity.CENTER);
        final LinearLayout.LayoutParams captionLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        captionLp.topMargin = dp(3);
        card.addView(caption, captionLp);
        return value;
    }

    private class DailyChart extends View {
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private int[] days;

        DailyChart(android.content.Context context) {
            super(context);
            textPaint.setTextSize(dp(10));
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        void setDays(int[] values) {
            days = values;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (days == null || days.length == 0) {
                return;
            }
            final int w = getWidth();
            final int h = getHeight();
            final int labelHeight = dp(18);
            final float chartH = h - labelHeight;
            int max = 1;
            for (int value : days) {
                max = Math.max(max, value);
            }
            final float slot = w / (float) days.length;
            final float barWidth = Math.min(dp(26), slot * 0.5f);
            barPaint.setColor(MyModSettings.accentColor());
            textPaint.setColor(COLOR_SUB);
            final String[] labels = {"6", "5", "4", "3", "2", "1", "сег"};
            for (int i = 0; i < days.length; i++) {
                final float cx = slot * (i + 0.5f);
                final float barH = Math.max(dp(2), chartH * days[i] / (float) max);
                barRect.set(cx - barWidth / 2f, chartH - barH, cx + barWidth / 2f, chartH);
                barPaint.setAlpha(90 + (int) (165f * days[i] / (float) max));
                canvas.drawRoundRect(barRect, barWidth / 2f, barWidth / 2f, barPaint);
                canvas.drawText(labels[i], cx, h - dp(4), textPaint);
            }
        }
    }
}
