package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class TaskBar {
    public interface Listener {
        void onWidgets();
        void onStart();
        void onSearch();
        void onExplorer();
        void onSettings();
        void onClock();
        void onVolume();
    }

    public static final class Bar {
        public final LinearLayout view;
        public final TextView clock;
        public final TextView date;
        public final FrameLayout start;
        public final LinearLayout pins;

        public Bar(LinearLayout view, TextView clock, TextView date, FrameLayout start, LinearLayout pins) {
            this.view = view;
            this.clock = clock;
            this.date = date;
            this.start = start;
            this.pins = pins;
        }
    }

    private TaskBar() {}

    public static Bar create(Context context, Visuals palette, Listener listener) {
        int h = Visuals.dp(context, 48);
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(palette.taskbar);
        bar.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, h));
        int pad = Visuals.dp(context, 8);
        bar.setPadding(pad, 0, pad, 0);

        bar.addView(pill(context, "Widgets", palette, () -> { if (listener != null) listener.onWidgets(); }));

        LinearLayout center = new LinearLayout(context);
        center.setOrientation(LinearLayout.HORIZONTAL);
        center.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams centerLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        bar.addView(center, centerLp);

        FrameLayout start = new FrameLayout(context);
        WinLogo logo = new WinLogo(context);
        int mark = Visuals.dp(context, 18);
        FrameLayout.LayoutParams markLp = new FrameLayout.LayoutParams(mark, mark, Gravity.CENTER);
        start.addView(logo, markLp);
        int startSize = Visuals.dp(context, 40);
        LinearLayout.LayoutParams startLp = new LinearLayout.LayoutParams(startSize, startSize);
        startLp.gravity = Gravity.CENTER_VERTICAL;
        start.setOnClickListener(v -> { if (listener != null) listener.onStart(); });
        center.addView(start, startLp);

        TextView search = pill(context, "Pesquisar", palette, () -> { if (listener != null) listener.onSearch(); });
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(Visuals.dp(context, 180), Visuals.dp(context, 32));
        searchLp.gravity = Gravity.CENTER_VERTICAL;
        searchLp.leftMargin = Visuals.dp(context, 6);
        search.setGravity(Gravity.CENTER_VERTICAL);
        search.setPadding(Visuals.dp(context, 14), 0, Visuals.dp(context, 14), 0);
        center.addView(search, searchLp);

        LinearLayout pins = new LinearLayout(context);
        pins.setOrientation(LinearLayout.HORIZONTAL);
        pins.setGravity(Gravity.CENTER_VERTICAL);
        center.addView(pins, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT));

        center.addView(iconBtn(context, "📁", palette, () -> { if (listener != null) listener.onExplorer(); }));
        center.addView(iconBtn(context, "⚙", palette, () -> { if (listener != null) listener.onSettings(); }));

        TextView chevron = label(context, "^", 12, palette.muted);
        chevron.setPadding(Visuals.dp(context, 6), 0, Visuals.dp(context, 4), 0);
        bar.addView(chevron);
        bar.addView(label(context, "Wi-Fi", 11, palette.ink));
        bar.addView(iconBtn(context, "🔊", palette, () -> { if (listener != null) listener.onVolume(); }));
        bar.addView(label(context, "100%", 11, palette.ink));

        LinearLayout clockCol = new LinearLayout(context);
        clockCol.setOrientation(LinearLayout.VERTICAL);
        clockCol.setGravity(Gravity.CENTER);
        clockCol.setPadding(Visuals.dp(context, 8), 0, Visuals.dp(context, 4), 0);
        TextView clock = label(context, "--:--", 12, palette.ink);
        clock.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        TextView date = label(context, "", 10, palette.muted);
        clockCol.addView(clock);
        clockCol.addView(date);
        clockCol.setOnClickListener(v -> { if (listener != null) listener.onClock(); });
        bar.addView(clockCol);

        return new Bar(bar, clock, date, start, pins);
    }

    private static TextView pill(Context context, String text, Visuals palette, Runnable tap) {
        TextView view = label(context, text, 13, palette.ink);
        view.setBackground(Visuals.round(0x33FFFFFF & palette.ink | 0x22000000, Visuals.dp(context, 16)));
        view.setPadding(Visuals.dp(context, 10), 0, Visuals.dp(context, 10), 0);
        view.setGravity(Gravity.CENTER);
        view.setOnClickListener(v -> tap.run());
        return view;
    }

    private static TextView iconBtn(Context context, String text, Visuals palette, Runnable tap) {
        TextView view = label(context, text, 16, palette.ink);
        int size = Visuals.dp(context, 40);
        view.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        view.setGravity(Gravity.CENTER);
        view.setOnClickListener(v -> tap.run());
        return view;
    }

    private static TextView label(Context context, String text, float sp, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        return view;
    }
}
