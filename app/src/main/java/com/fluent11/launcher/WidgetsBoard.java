package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class WidgetsBoard {
    private WidgetsBoard() {}

    public static android.view.View create(Context context, Visuals palette) {
        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(Visuals.round(0xE6161B22, Visuals.dp(context, 8)));
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Visuals.dp(context, 16);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        Locale br = new Locale("pt", "BR");
        TextView time = text(context, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), 42, palette.ink, true);
        root.addView(time);
        root.addView(text(context, LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", br)), 14, palette.muted, false));

        LinearLayout weather = card(context);
        weather.addView(text(context, "22°", 28, palette.ink, true));
        weather.addView(text(context, "Parcialmente nublado", 13, palette.muted, false));
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        gap.topMargin = Visuals.dp(context, 16);
        root.addView(weather, gap);

        LinearLayout agenda = card(context);
        agenda.addView(text(context, "Agenda", 16, palette.ink, true));
        agenda.addView(text(context, "Nenhum compromisso hoje", 13, palette.muted, false));
        LinearLayout.LayoutParams gap2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        gap2.topMargin = Visuals.dp(context, 10);
        root.addView(agenda, gap2);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(Visuals.dp(context, 300), LinearLayout.LayoutParams.MATCH_PARENT));
        return scroll;
    }

    private static LinearLayout card(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(Visuals.round(0xFF243044, Visuals.dp(context, 8)));
        int pad = Visuals.dp(context, 12);
        box.setPadding(pad, pad, pad, pad);
        return box;
    }

    private static TextView text(Context context, String value, float sp, int color, boolean strong) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (strong) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }
}
