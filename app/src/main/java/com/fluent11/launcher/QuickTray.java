package com.fluent11.launcher;

import android.content.Context;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class QuickTray {
    public interface Listener {
        void onOpenSettings();
    }

    private QuickTray() {}

    public static android.view.View create(Context context, Visuals palette, Listener listener) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Visuals.round(0xF01C1C1C, Visuals.dp(context, 8)));
        int pad = Visuals.dp(context, 12);
        card.setPadding(pad, pad, pad, pad);
        card.setLayoutParams(new LinearLayout.LayoutParams(Visuals.dp(context, 320), LinearLayout.LayoutParams.WRAP_CONTENT));

        String[] names = {"Wi-Fi", "Bluetooth", "Modo avião", "Lanterna", "Rotação", "Economia"};
        for (int i = 0; i < names.length; i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(tile(context, palette, names[i]), weight());
            if (i + 1 < names.length) {
                LinearLayout.LayoutParams gap = weight();
                gap.leftMargin = Visuals.dp(context, 8);
                row.addView(tile(context, palette, names[i + 1]), gap);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = Visuals.dp(context, 8);
            card.addView(row, rowLp);
        }
        TextView settings = new TextView(context);
        settings.setText("Ajustes");
        settings.setTextColor(palette.accent);
        settings.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        settings.setGravity(Gravity.END);
        settings.setPadding(0, Visuals.dp(context, 6), Visuals.dp(context, 4), 0);
        settings.setOnClickListener(v -> { if (listener != null) listener.onOpenSettings(); });
        card.addView(settings);
        return card;
    }

    private static TextView tile(Context context, Visuals palette, String name) {
        TextView view = new TextView(context);
        view.setText(name);
        view.setTextColor(palette.ink);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        view.setGravity(Gravity.CENTER);
        view.setBackground(Visuals.round(0xFF2C2C2C, Visuals.dp(context, 6)));
        view.setPadding(Visuals.dp(context, 10), Visuals.dp(context, 16), Visuals.dp(context, 10), Visuals.dp(context, 16));
        view.setOnClickListener(v -> {
            Object on = v.getTag();
            boolean next = !(on instanceof Boolean) || !((Boolean) on);
            v.setTag(next);
            v.setBackground(Visuals.round(next ? palette.accent : 0xFF2C2C2C, Visuals.dp(context, 6)));
            view.setTextColor(next ? palette.accentInk : palette.ink);
        });
        return view;
    }

    private static LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }
}
