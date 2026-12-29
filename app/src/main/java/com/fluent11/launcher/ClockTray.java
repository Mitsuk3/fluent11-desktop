package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ClockTray {
    private ClockTray() {}

    public static android.view.View create(Context context, Visuals palette) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Visuals.round(0xF01C1C1C, Visuals.dp(context, 8)));
        int pad = Visuals.dp(context, 12);
        card.setPadding(pad, pad, pad, pad);
        card.setLayoutParams(new LinearLayout.LayoutParams(Visuals.dp(context, 320), LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout head = new LinearLayout(context);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text(context, "Notificações", 14, palette.ink, true);
        head.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView clear = text(context, "Limpar", 13, palette.accent, false);
        LinearLayout notes = new LinearLayout(context);
        notes.setOrientation(LinearLayout.VERTICAL);
        clear.setOnClickListener(v -> notes.setVisibility(android.view.View.GONE));
        head.addView(clear);
        card.addView(head);
        notes.addView(note(context, palette, "Correio", "Nova mensagem."));
        notes.addView(note(context, palette, "Clima", "Possibilidade de chuva."));
        card.addView(notes);

        Locale br = new Locale("pt", "BR");
        LocalDate today = LocalDate.now();
        TextView date = text(context, today.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", br)), 13, palette.ink, true);
        date.setPadding(0, Visuals.dp(context, 12), 0, Visuals.dp(context, 8));
        card.addView(date);

        YearMonth month = YearMonth.from(today);
        String[] weeks = {"S", "T", "Q", "Q", "S", "S", "D"};
        card.addView(weekRow(context, palette, weeks, false, today, 0));
        int first = month.atDay(1).getDayOfWeek().getValue();
        int offset = first - 1;
        int day = 1;
        int length = month.lengthOfMonth();
        int guard = 0;
        while (day <= length && guard < 8) {
            guard++;
            String[] cells = new String[7];
            for (int c = 0; c < 7; c++) {
                if ((day == 1 && c < offset) || day > length) {
                    cells[c] = "";
                } else {
                    cells[c] = String.valueOf(day);
                    day++;
                }
            }
            card.addView(weekRow(context, palette, cells, true, today, today.getDayOfMonth()));
        }
        return card;
    }

    private static LinearLayout note(Context context, Visuals palette, String title, String body) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, Visuals.dp(context, 8), 0, Visuals.dp(context, 4));
        row.addView(text(context, title, 13, palette.ink, true));
        row.addView(text(context, body, 12, palette.muted, false));
        return row;
    }

    private static LinearLayout weekRow(Context context, Visuals palette, String[] cells, boolean days, LocalDate today, int todayNum) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (String cell : cells) {
            TextView view = text(context, cell, 12, days ? palette.ink : palette.muted, false);
            view.setGravity(Gravity.CENTER);
            if (days && String.valueOf(todayNum).equals(cell)) {
                view.setTextColor(palette.accentInk);
                view.setBackground(Visuals.round(palette.accent, Visuals.dp(context, 12)));
                view.setTypeface(Typeface.DEFAULT_BOLD);
            }
            row.addView(view, new LinearLayout.LayoutParams(0, Visuals.dp(context, 28), 1f));
        }
        return row;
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
