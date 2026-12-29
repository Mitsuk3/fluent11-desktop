package com.fluent11.launcher;

import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

public final class SearchResults {
    public interface Listener {
        void onLaunch(AppEntry app);
    }

    private SearchResults() {}

    public static void fill(LinearLayout host, List<AppEntry> apps, String query, Visuals palette, Listener listener) {
        if (host == null) return;
        host.removeAllViews();
        if (apps == null) return;
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        int added = 0;
        for (AppEntry app : apps) {
            if (added >= 8) break;
            String label = app.label == null ? "" : app.label;
            if (!needle.isEmpty() && !label.toLowerCase(Locale.ROOT).contains(needle)) continue;
            LinearLayout row = new LinearLayout(host.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int h = Visuals.dp(host.getContext(), 44);
            row.setMinimumHeight(h);
            row.setPadding(Visuals.dp(host.getContext(), 8), 0, Visuals.dp(host.getContext(), 8), 0);
            ImageView icon = new ImageView(host.getContext());
            int size = Visuals.dp(host.getContext(), 28);
            try {
                if (app.icon != null) icon.setImageDrawable(app.icon);
            } catch (Exception ignored) {
            }
            row.addView(icon, new LinearLayout.LayoutParams(size, size));
            TextView text = new TextView(host.getContext());
            text.setText(label);
            text.setTextColor(palette.ink);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            text.setSingleLine(true);
            text.setEllipsize(android.text.TextUtils.TruncateAt.END);
            text.setPadding(Visuals.dp(host.getContext(), 10), 0, 0, 0);
            row.addView(text, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.setOnClickListener(v -> { if (listener != null) listener.onLaunch(app); });
            host.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            added++;
        }
    }
}
