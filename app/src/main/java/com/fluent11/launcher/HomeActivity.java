package com.fluent11.launcher;

import android.app.Activity;
import android.app.WallpaperManager;
import android.app.role.RoleManager;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HomeActivity extends Activity implements SettingsPage.Host {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, WinFrame.Frame> windows = new LinkedHashMap<>();
    private final List<AppEntry> apps = new ArrayList<>();

    private ShellState state;
    private Visuals palette;
    private FrameLayout root;
    private FrameLayout stage;
    private View scrim;
    private StartPanel.Panel start;
    private View power;
    private View widgets;
    private View quick;
    private View clock;
    private View splash;
    private TaskBar.Bar taskbar;
    private String query = "";
    private int insetBottom;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            paintClock();
            handler.postDelayed(this, 15000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            state = ShellState.load(this);
            if (Build.VERSION.SDK_INT >= 33) {
                getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0, this::handleBack);
            }
            mount();
        } catch (Throwable error) {
            TextView fail = new TextView(this);
            fail.setText("Não foi possível abrir a área de trabalho.\n" + error.getClass().getSimpleName());
            fail.setTextColor(0xFFFFFFFF);
            fail.setPadding(48, 48, 48, 48);
            setContentView(fail);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadApps();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(ticker);
        super.onDestroy();
    }

    @Override
    @Deprecated
    public void onBackPressed() {
        handleBack();
    }

    private void mount() {
        palette = Visuals.palette(state);
        setupWindow();
        root = new FrameLayout(this);
        WallpaperView wallpaper = new WallpaperView(this);
        wallpaper.setWallpaperId(state.wallpaper);
        root.addView(wallpaper, match());

        DeskIcons.Listener desk = new DeskIcons.Listener() {
            @Override public void onEstePc() { openExplorer(); }
            @Override public void onBrowser() { openBrowser(); }
            @Override public void onSettings() { openSettings(); }
        };
        LinearLayout icons = DeskIcons.create(this, palette, desk);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        iconLp.topMargin = dp(12);
        iconLp.leftMargin = dp(8);
        root.addView(icons, iconLp);

        stage = new FrameLayout(this);
        root.addView(stage, match());

        scrim = new View(this);
        scrim.setBackgroundColor(0x66000000);
        scrim.setVisibility(View.GONE);
        scrim.setOnClickListener(v -> hideFlyouts());
        root.addView(scrim, match());

        start = StartPanel.create(this, palette, new StartPanel.Listener() {
            @Override public void onLaunch(AppEntry app) { launch(app); }
            @Override public void onPower() { togglePower(); }
            @Override public void onUser() { openSettings(); }
            @Override public void onQuery(String text) {
                query = text == null ? "" : text;
                renderStart();
            }
        });
        start.view.setVisibility(View.GONE);
        FrameLayout.LayoutParams startLp = new FrameLayout.LayoutParams(dp(560), dp(460), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        startLp.bottomMargin = dp(56);
        root.addView(start.view, startLp);

        power = PowerFlyout.create(this, palette, new PowerFlyout.Listener() {
            @Override public void onSettings() { hideFlyouts(); openSettings(); }
            @Override public void onShutdown() { fade("Desligando…"); }
            @Override public void onRestart() { fade("Reiniciando…"); }
        });
        power.setVisibility(View.GONE);
        FrameLayout.LayoutParams powerLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        powerLp.bottomMargin = dp(112);
        powerLp.leftMargin = dp(360);
        root.addView(power, powerLp);

        widgets = WidgetsBoard.create(this, palette);
        widgets.setVisibility(View.GONE);
        FrameLayout.LayoutParams widgetLp = new FrameLayout.LayoutParams(dp(300), FrameLayout.LayoutParams.MATCH_PARENT, Gravity.START);
        widgetLp.topMargin = dp(12);
        widgetLp.bottomMargin = dp(60);
        widgetLp.leftMargin = dp(8);
        root.addView(widgets, widgetLp);

        quick = QuickTray.create(this, palette, this::openSettings);
        quick.setVisibility(View.GONE);
        FrameLayout.LayoutParams quickLp = new FrameLayout.LayoutParams(dp(320), FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        quickLp.bottomMargin = dp(56);
        quickLp.rightMargin = dp(12);
        root.addView(quick, quickLp);

        clock = ClockTray.create(this, palette);
        clock.setVisibility(View.GONE);
        FrameLayout.LayoutParams clockLp = new FrameLayout.LayoutParams(dp(320), FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        clockLp.bottomMargin = dp(56);
        clockLp.rightMargin = dp(8);
        root.addView(clock, clockLp);

        taskbar = TaskBar.create(this, palette, new TaskBar.Listener() {
            @Override public void onWidgets() { toggle(widgets); }
            @Override public void onStart() { toggleStart(false); }
            @Override public void onSearch() { toggleStart(true); }
            @Override public void onExplorer() { openExplorer(); }
            @Override public void onSettings() { openSettings(); }
            @Override public void onClock() { toggle(clock); }
            @Override public void onVolume() { toggle(quick); }
        });
        root.addView(taskbar.view, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, dp(48), Gravity.BOTTOM));

        splash = new TextView(this);
        ((TextView) splash).setGravity(Gravity.CENTER);
        ((TextView) splash).setTextColor(0xFFFFFFFF);
        ((TextView) splash).setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        splash.setBackgroundColor(0xFF000000);
        splash.setVisibility(View.GONE);
        root.addView(splash, match());

        setContentView(root);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                insetBottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            }
            taskbar.view.setPadding(taskbar.view.getPaddingLeft(), 0, taskbar.view.getPaddingRight(), Math.max(0, insetBottom / 4));
            return insets;
        });
        root.requestApplyInsets();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
        loadApps();
    }

    private void setupWindow() {
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(0x00000000);
        getWindow().setNavigationBarColor(0x00000000);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams attrs = getWindow().getAttributes();
            attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(attrs);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        }
    }

    private void loadApps() {
        new Thread(() -> {
            List<AppEntry> loaded = AppIndex.load(getPackageManager());
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                apps.clear();
                apps.addAll(loaded);
                renderStart();
                renderPins();
            });
        }, "fluent11-apps").start();
    }

    private void renderStart() {
        if (start == null) return;
        start.grid.removeAllViews();
        String needle = query.trim().toLowerCase(Locale.ROOT);
        ArrayList<AppEntry> shown = new ArrayList<>();
        for (AppEntry app : apps) {
            String label = app.label == null ? "" : app.label;
            if (!needle.isEmpty() && !label.toLowerCase(Locale.ROOT).contains(needle)) continue;
            shown.add(app);
        }
        if (shown.isEmpty()) {
            start.grid.addView(muted(needle.isEmpty() ? "Nenhum aplicativo visível." : "Nada encontrado."));
        }
        int cols = 6;
        LinearLayout row = null;
        for (int i = 0; i < shown.size(); i++) {
            if (i % cols == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                start.grid.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            }
            row.addView(cell(shown.get(i)), new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        if (row != null && shown.size() % cols != 0) {
            int missing = cols - (shown.size() % cols);
            for (int i = 0; i < missing; i++) {
                row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
            }
        }
        if (needle.isEmpty()) {
            ArrayList<AppEntry> recent = new ArrayList<>();
            for (String key : state.recentList()) {
                for (AppEntry app : apps) {
                    if (key.equals(app.key())) recent.add(app);
                }
            }
            SearchResults.fill(start.recommended, recent, "", palette, this::launch);
        } else {
            SearchResults.fill(start.recommended, apps, needle, palette, this::launch);
        }
    }

    private View cell(AppEntry app) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(4), dp(8), dp(4), dp(8));
        ImageView icon = new ImageView(this);
        int size = dp(40);
        try {
            if (app.icon != null) icon.setImageDrawable(app.icon);
        } catch (Exception ignored) {
        }
        box.addView(icon, new LinearLayout.LayoutParams(size, size));
        TextView label = new TextView(this);
        label.setText(app.label);
        label.setTextColor(0xFFF3F3F3);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        box.addView(label);
        box.setOnClickListener(v -> launch(app));
        return box;
    }

    private void renderPins() {
        if (taskbar == null) return;
        taskbar.pins.removeAllViews();
        int count = 0;
        for (String key : state.recentList()) {
            if (count >= 4) break;
            for (AppEntry app : apps) {
                if (!key.equals(app.key())) continue;
                ImageView icon = new ImageView(this);
                int size = dp(28);
                try {
                    Drawable drawable = app.icon;
                    if (drawable != null) icon.setImageDrawable(drawable);
                } catch (Exception ignored) {
                }
                icon.setOnClickListener(v -> launch(app));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
                lp.gravity = Gravity.CENTER_VERTICAL;
                lp.leftMargin = dp(8);
                taskbar.pins.addView(icon, lp);
                count++;
            }
        }
    }

    private void launch(AppEntry app) {
        if (app == null || app.component == null) return;
        hideFlyouts();
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setComponent(app.component);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            state.pushRecent(app.key());
            state.save(this);
            renderPins();
        } catch (Exception e) {
            Toast.makeText(this, "Não abriu " + app.label, Toast.LENGTH_SHORT).show();
        }
    }

    private void openBrowser() {
        hideFlyouts();
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_APP_BROWSER);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Nenhum navegador encontrado", Toast.LENGTH_SHORT).show();
        }
    }

    private void openExplorer() {
        hideFlyouts();
        openWindow("explorer", "Este PC", ExplorerPane.create(this, palette), dp(72), dp(18));
    }

    private void openSettings() {
        hideFlyouts();
        openWindow("settings", "Configurações", SettingsDesk.create(this, state, palette, this), dp(96), dp(28));
    }

    private void openWindow(String id, String title, View content, int left, int top) {
        WinFrame.Frame frame = windows.get(id);
        if (frame == null) {
            frame = WinFrame.create(this, palette, title, new WinFrame.Listener() {
                @Override public void onClose() { closeWindow(id); }
                @Override public void onMin() {
                    WinFrame.Frame current = windows.get(id);
                    if (current != null) current.view.setVisibility(View.GONE);
                }
                @Override public void onMax(boolean maximized) { layoutWindow(id, maximized, left, top); }
            });
            frame.body.addView(content, match());
            windows.put(id, frame);
            stage.addView(frame.view);
            layoutWindow(id, false, left, top);
        } else {
            frame.view.setVisibility(View.VISIBLE);
            frame.view.bringToFront();
        }
    }

    private void layoutWindow(String id, boolean maximized, int left, int top) {
        WinFrame.Frame frame = windows.get(id);
        if (frame == null) return;
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                maximized ? FrameLayout.LayoutParams.MATCH_PARENT : (int) (screenW * 0.72f),
                maximized ? FrameLayout.LayoutParams.MATCH_PARENT : (int) (screenH * 0.78f));
        if (!maximized) {
            lp.gravity = Gravity.START | Gravity.TOP;
            lp.leftMargin = left;
            lp.topMargin = top;
        } else {
            lp.bottomMargin = dp(48);
        }
        frame.view.setLayoutParams(lp);
    }

    private void closeWindow(String id) {
        WinFrame.Frame frame = windows.remove(id);
        if (frame != null) stage.removeView(frame.view);
    }

    private void toggleStart(boolean focusSearch) {
        boolean show = start.view.getVisibility() != View.VISIBLE || focusSearch;
        hideFlyouts();
        if (show) {
            scrim.setVisibility(View.VISIBLE);
            start.view.setVisibility(View.VISIBLE);
            if (focusSearch) start.search.requestFocus();
        }
    }

    private void togglePower() {
        power.setVisibility(power.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    private void toggle(View panel) {
        boolean show = panel.getVisibility() != View.VISIBLE;
        hideFlyouts();
        if (show) {
            scrim.setVisibility(View.VISIBLE);
            panel.setVisibility(View.VISIBLE);
            if (panel == widgets) widgets.bringToFront();
        }
    }

    private void hideFlyouts() {
        scrim.setVisibility(View.GONE);
        start.view.setVisibility(View.GONE);
        power.setVisibility(View.GONE);
        widgets.setVisibility(View.GONE);
        quick.setVisibility(View.GONE);
        clock.setVisibility(View.GONE);
    }

    private void handleBack() {
        if (splash.getVisibility() == View.VISIBLE) {
            splash.setVisibility(View.GONE);
            return;
        }
        if (start.view.getVisibility() == View.VISIBLE || power.getVisibility() == View.VISIBLE
                || widgets.getVisibility() == View.VISIBLE || quick.getVisibility() == View.VISIBLE
                || clock.getVisibility() == View.VISIBLE) {
            hideFlyouts();
            return;
        }
        if (!windows.isEmpty()) {
            String last = null;
            for (String id : windows.keySet()) last = id;
            closeWindow(last);
            return;
        }
        moveTaskToBack(true);
    }

    private void fade(String message) {
        hideFlyouts();
        ((TextView) splash).setText(message);
        splash.setVisibility(View.VISIBLE);
        handler.postDelayed(() -> {
            if (!isDestroyed()) splash.setVisibility(View.GONE);
        }, 900);
    }

    private void paintClock() {
        if (taskbar == null) return;
        LocalDateTime now = LocalDateTime.now();
        taskbar.clock.setText(now.format(DateTimeFormatter.ofPattern("HH:mm")));
        taskbar.date.setText(now.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    private TextView muted(String value) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(palette.muted);
        view.setPadding(dp(12), dp(12), dp(12), dp(12));
        return view;
    }

    private FrameLayout.LayoutParams match() {
        return new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
    }

    private int dp(float value) {
        return Visuals.dp(this, value);
    }

    @Override
    public void onChanged() {
        state.save(this);
        String text = query;
        mount();
        query = text;
        renderStart();
    }

    @Override
    public void requestHome() {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                RoleManager roles = (RoleManager) getSystemService(ROLE_SERVICE);
                if (roles != null && !roles.isRoleHeld(RoleManager.ROLE_HOME)) {
                    startActivity(roles.createRequestRoleIntent(RoleManager.ROLE_HOME));
                    return;
                }
            }
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "Abra os ajustes e escolha o app de início", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void applyWallpaper() {
        final int w = Math.max(getResources().getDisplayMetrics().widthPixels, 720);
        final int h = Math.max(getResources().getDisplayMetrics().heightPixels, 720);
        final String id = state.wallpaper;
        new Thread(() -> {
            try {
                android.graphics.Bitmap bitmap = Visuals.renderWallpaper(w, h, id);
                WallpaperManager.getInstance(this).setBitmap(bitmap);
                bitmap.recycle();
            } catch (Exception ignored) {
                runOnUiThread(() -> {
                    if (!isDestroyed()) Toast.makeText(this, "O Android recusou o papel de parede", Toast.LENGTH_LONG).show();
                });
            }
        }, "fluent11-wall").start();
    }

    @Override
    public void openAndroidSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "Não foi possível abrir os ajustes", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void reset() {
        state.resetVisual();
        onChanged();
    }

    @Override
    public void close() {
        closeWindow("settings");
    }
}
