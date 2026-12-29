package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class WinFrame {
    public interface Listener {
        void onClose();
        void onMin();
        void onMax(boolean maximized);
    }

    public static final class Frame {
        public final FrameLayout view;
        public final FrameLayout body;
        public final TextView title;

        public Frame(FrameLayout view, FrameLayout body, TextView title) {
            this.view = view;
            this.body = body;
            this.title = title;
        }
    }

    private WinFrame() {}

    public static Frame create(Context context, Visuals palette, String titleText, Listener listener) {
        float radius = Visuals.dp(context, 8);
        FrameLayout view = new FrameLayout(context);
        view.setBackgroundColor(0xFF202020);
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
            }
        });

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        view.addView(column, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(0xFF2B2B2B);
        int barH = Visuals.dp(context, 36);
        column.addView(bar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, barH));

        TextView title = new TextView(context);
        title.setText(titleText == null ? "" : titleText);
        title.setTextColor(palette.ink);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        title.setPadding(Visuals.dp(context, 12), 0, Visuals.dp(context, 8), 0);
        bar.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        boolean[] max = {false};
        bar.addView(caption(context, "—", false, () -> { if (listener != null) listener.onMin(); }));
        TextView maxBtn = caption(context, "□", false, () -> {
            max[0] = !max[0];
            if (listener != null) listener.onMax(max[0]);
        });
        bar.addView(maxBtn);
        bar.addView(caption(context, "✕", true, () -> { if (listener != null) listener.onClose(); }));

        FrameLayout body = new FrameLayout(context);
        column.addView(body, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return new Frame(view, body, title);
    }

    private static TextView caption(Context context, String glyph, boolean close, Runnable tap) {
        TextView view = new TextView(context);
        view.setText(glyph);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setGravity(Gravity.CENTER);
        int size = Visuals.dp(context, 36);
        view.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        view.setOnClickListener(v -> tap.run());
        if (close) {
            view.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
                    v.setBackgroundColor(0xFFC42B1C);
                } else {
                    v.setBackgroundColor(0x00000000);
                }
                return false;
            });
        }
        return view;
    }
}
