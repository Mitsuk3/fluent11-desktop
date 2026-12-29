package com.fluent11.launcher;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class PowerFlyout {
    private static final int CARD = 0xFF2C2C2C;
    private static final int PRESSED = 0xFF3A3A3A;
    private static final int LABEL = 0xFFFFFFFF;

    public interface Listener {
        void onSettings();

        void onShutdown();

        void onRestart();
    }

    private PowerFlyout() {}

    public static View create(Context context, Visuals palette, Listener listener) {
        if (context == null) return null;
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int inset = Visuals.dp(context, 4);
        card.setPadding(inset, inset, inset, inset);
        card.setBackground(Visuals.round(cardColor(palette), Visuals.dp(context, 8)));
        card.setClipToOutline(true);
        card.addView(row(context, "Configurações de Início", listener == null ? null : listener::onSettings));
        card.addView(row(context, "Desligar", listener == null ? null : listener::onShutdown));
        card.addView(row(context, "Reiniciar", listener == null ? null : listener::onRestart));
        return card;
    }

    private static int cardColor(Visuals palette) {
        if (palette == null) return CARD;
        int surface = palette.surface;
        if ((surface >>> 24) == 0xFF) return surface;
        return CARD;
    }

    private static TextView row(Context context, String label, Runnable action) {
        TextView view = new TextView(context);
        view.setText(label);
        view.setTextColor(LABEL);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        view.setSingleLine(true);
        view.setIncludeFontPadding(false);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        int pad = Visuals.dp(context, 12);
        view.setPadding(pad, pad, pad, pad);
        view.setClickable(true);
        view.setFocusable(true);
        view.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Visuals.dp(context, 40)));
        GradientDrawable background = new GradientDrawable();
        background.setColor(new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_pressed},
                        new int[]{}
                },
                new int[]{PRESSED, 0x00000000}
        ));
        view.setBackground(background);
        view.setOnClickListener(v -> {
            if (action != null) action.run();
        });
        return view;
    }
}
