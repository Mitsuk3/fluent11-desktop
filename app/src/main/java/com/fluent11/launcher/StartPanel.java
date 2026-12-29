package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class StartPanel {
    public interface Listener {
        void onLaunch(AppEntry app);
        void onPower();
        void onUser();
        void onQuery(String text);
    }

    public static final class Panel {
        public final View view;
        public final LinearLayout grid;
        public final LinearLayout recommended;
        public final EditText search;

        public Panel(View view, LinearLayout grid, LinearLayout recommended, EditText search) {
            this.view = view;
            this.grid = grid;
            this.recommended = recommended;
            this.search = search;
        }
    }

    private StartPanel() {}

    public static Panel create(Context context, Visuals palette, Listener listener) {
        float radius = Visuals.dp(context, 8);
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Visuals.round(palette.surface, radius));
        root.setClipToOutline(true);
        root.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        root.setClickable(true);
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int minWidth = Visuals.dp(context, 520);
        if (screenWidth >= minWidth) {
            root.setMinimumWidth(minWidth);
        }
        root.setLayoutParams(new ViewGroup.LayoutParams(Visuals.dp(context, 560), Visuals.dp(context, 460)));

        EditText search = buildSearch(context, palette, listener);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int inset = Visuals.dp(context, 12);
        searchLp.setMargins(inset, inset, inset, Visuals.dp(context, 4));
        root.addView(search, searchLp);

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(label(context, "Aplicativos", 14, palette.ink, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(label(context, "Todos", 12, palette.muted, false));
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        headerLp.setMargins(inset, Visuals.dp(context, 8), inset, Visuals.dp(context, 4));
        root.addView(header, headerLp);

        LinearLayout grid = new LinearLayout(context);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setMinimumHeight(Visuals.dp(context, 180));

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setMinimumHeight(Visuals.dp(context, 180));
        scroll.addView(grid, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollLp.setMargins(Visuals.dp(context, 8), 0, Visuals.dp(context, 8), 0);
        root.addView(scroll, scrollLp);

        TextView recommendedTitle = label(context, "Recomendados", 13, palette.ink, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.setMargins(inset, Visuals.dp(context, 8), inset, Visuals.dp(context, 4));
        root.addView(recommendedTitle, titleLp);

        LinearLayout recommended = new LinearLayout(context);
        recommended.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams recommendedLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        recommendedLp.setMargins(Visuals.dp(context, 8), 0, Visuals.dp(context, 8), Visuals.dp(context, 8));
        root.addView(recommended, recommendedLp);

        View divider = new View(context);
        divider.setBackgroundColor(palette.line);
        root.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, Visuals.dp(context, 1))));

        root.addView(buildFooter(context, palette, listener));
        return new Panel(root, grid, recommended, search);
    }

    private static EditText buildSearch(Context context, Visuals palette, Listener listener) {
        EditText search = new EditText(context);
        search.setHint("Digite aqui para pesquisar");
        search.setHintTextColor(palette.muted);
        search.setTextColor(palette.ink);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setBackground(Visuals.round(darken(palette.surface, 18), Visuals.dp(context, 4)));
        int padH = Visuals.dp(context, 14);
        int padV = Visuals.dp(context, 10);
        search.setPadding(padH, padV, padH, padV);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (listener != null) listener.onQuery(s == null ? "" : s.toString());
            }
        });
        search.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_SEARCH) return false;
            if (listener != null) {
                CharSequence text = search.getText();
                listener.onQuery(text == null ? "" : text.toString());
            }
            return true;
        });
        return search;
    }

    private static LinearLayout buildFooter(Context context, Visuals palette, Listener listener) {
        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setBackgroundColor(darken(palette.surface, 32));
        int pad = Visuals.dp(context, 10);
        footer.setPadding(pad, pad, pad, pad);

        LinearLayout user = new LinearLayout(context);
        user.setOrientation(LinearLayout.HORIZONTAL);
        user.setGravity(Gravity.CENTER_VERTICAL);
        user.setClickable(true);
        user.setContentDescription("Este aparelho");
        user.setOnClickListener(v -> {
            if (listener != null) listener.onUser();
        });

        TextView avatar = new TextView(context);
        avatar.setText("\uD83D\uDC64");
        avatar.setGravity(Gravity.CENTER);
        avatar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        int avatarSize = Visuals.dp(context, 28);
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(avatarSize, avatarSize);
        avatarLp.rightMargin = Visuals.dp(context, 8);
        avatar.setBackground(Visuals.round(Visuals.withAlpha(palette.ink, 14), avatarSize / 2f));
        user.addView(avatar, avatarLp);
        user.addView(label(context, "Este aparelho", 13, palette.ink, false));

        TextView power = new TextView(context);
        power.setText("\u23FB");
        power.setTextColor(palette.ink);
        power.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        power.setGravity(Gravity.CENTER);
        power.setClickable(true);
        power.setContentDescription("Energia");
        int powerSize = Visuals.dp(context, 36);
        power.setBackground(Visuals.round(Visuals.withAlpha(palette.ink, 12), powerSize / 2f));
        power.setOnClickListener(v -> {
            if (listener != null) listener.onPower();
        });

        footer.addView(user, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        footer.addView(power, new LinearLayout.LayoutParams(powerSize, powerSize));
        footer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return footer;
    }

    private static TextView label(Context context, String text, float sp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.SANS_SERIF);
        return view;
    }

    private static int darken(int color, int delta) {
        int a = (color >>> 24) & 0xFF;
        int r = Math.max(0, ((color >> 16) & 0xFF) - delta);
        int g = Math.max(0, ((color >> 8) & 0xFF) - delta);
        int b = Math.max(0, (color & 0xFF) - delta);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
