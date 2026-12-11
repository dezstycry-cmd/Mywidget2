package com.example.mywidgetapp;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "widget_prefs";
    private static final String KEY_OFFSET = "day_offset";
    private TextView date, schedule;
    private int offset;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF09090B);
        getWindow().setNavigationBarColor(0xFF09090B);
        getWindow().getDecorView().setSystemUiVisibility(0);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        offset = prefs.getInt(KEY_OFFSET, 0);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(28), dp(20), dp(20));
        page.setBackgroundColor(0xFF09090B);

        TextView heading = new TextView(this);
        heading.setText("РАСПИСАНИЕ");
        heading.setTextColor(0xFFFF2D55);
        heading.setTextSize(12);
        heading.setLetterSpacing(.12f);
        page.addView(heading);

        date = new TextView(this);
        date.setTextColor(0xFFFFFFFF);
        date.setTextSize(27);
        date.setTypeface(null, 1);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-1, -2);
        dateLp.topMargin = dp(8);
        page.addView(date, dateLp);

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        Button prev = button("‹");
        Button today = button("Сегодня");
        Button next = button("›");
        nav.addView(prev, new LinearLayout.LayoutParams(0, dp(48), 1));
        nav.addView(today, new LinearLayout.LayoutParams(0, dp(48), 2));
        nav.addView(next, new LinearLayout.LayoutParams(0, dp(48), 1));
        LinearLayout.LayoutParams navLp = new LinearLayout.LayoutParams(-1, -2);
        navLp.topMargin = dp(16);
        page.addView(nav, navLp);

        Button edit = button("✎  Редактировать расписание");
        LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(-1, dp(48));
        editLp.topMargin = dp(10);
        page.addView(edit, editLp);
        edit.setOnClickListener(v -> startActivity(new Intent(this, ScheduleEditorActivity.class)
                .putExtra("day", dayOfWeekForOffset())));

        schedule = new TextView(this);
        schedule.setTextColor(0xFFF4F4F5);
        schedule.setTextSize(16);
        schedule.setLineSpacing(dp(8), 1f);
        schedule.setPadding(dp(16), dp(18), dp(16), dp(18));
        schedule.setBackgroundColor(0xFF19191F);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(-1, 0, 1);
        listLp.topMargin = dp(18);
        page.addView(schedule, listLp);

        TextView hint = new TextView(this);
        hint.setText("Добавьте виджет на главный экран, чтобы видеть текущий урок и таймер в реальном времени.");
        hint.setTextColor(0xFF8E8E93);
        hint.setTextSize(13);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = dp(16);
        page.addView(hint, hintLp);

        setContentView(page);
        prev.setOnClickListener(v -> change(-1));
        next.setOnClickListener(v -> change(1));
        today.setOnClickListener(v -> { offset = 0; saveAndRender(); });
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        if (date != null) render();
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF292930));
        return b;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private void change(int d) { offset += d; saveAndRender(); }
    private void saveAndRender() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(KEY_OFFSET, offset).apply();
        Intent update = new Intent(this, ScheduleWidget.class).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        update.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,
                AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this, ScheduleWidget.class)));
        sendBroadcast(update);
        render();
    }
    private int dayOfWeekForOffset() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, offset);
        return c.get(Calendar.DAY_OF_WEEK);
    }

    private void render() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, offset);
        boolean today = offset == 0;
        date.setText(today ? "Сегодня" :
                new SimpleDateFormat("EEEE, d MMMM", new Locale("ru")).format(c.getTime()));
        String raw = ScheduleWidgetData.forDay(this, c.get(Calendar.DAY_OF_WEEK));
        if (raw == null || raw.trim().isEmpty()) {
            schedule.setText("Выходной\n\nМожно отдохнуть 😎");
            return;
        }
        StringBuilder out = new StringBuilder();
        for (String line : raw.split("\\n")) {
            if (out.length() > 0) out.append("\n");
            out.append(line);
        }
        schedule.setText(out.toString());
    }
}
