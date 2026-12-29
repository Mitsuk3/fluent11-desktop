package com.fluent11.launcher;

import android.content.Context;
import android.os.Environment;
import android.os.StatFs;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ExplorerPane {
    private ExplorerPane() {}

    public static android.view.View create(Context context, Visuals palette) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(0xFF1A1A1A);

        LinearLayout nav = new LinearLayout(context);
        nav.setOrientation(LinearLayout.VERTICAL);
        nav.setBackgroundColor(0xFF141414);
        nav.setPadding(Visuals.dp(context, 8), Visuals.dp(context, 8), Visuals.dp(context, 8), Visuals.dp(context, 8));
        root.addView(nav, new LinearLayout.LayoutParams(Visuals.dp(context, 148), LinearLayout.LayoutParams.MATCH_PARENT));

        LinearLayout right = new LinearLayout(context);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setPadding(Visuals.dp(context, 12), Visuals.dp(context, 8), Visuals.dp(context, 12), Visuals.dp(context, 8));
        root.addView(right, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        TextView crumb = text(context, "Início", 13, palette.ink, true);
        right.addView(crumb);
        TextView back = text(context, "Voltar", 13, palette.accent, false);
        back.setPadding(0, Visuals.dp(context, 4), 0, Visuals.dp(context, 6));
        right.addView(back);

        ScrollView scroll = new ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        right.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        File[] homes = new File[]{
                dir(Environment.DIRECTORY_DOWNLOADS),
                dir(Environment.DIRECTORY_DOCUMENTS),
                dir(Environment.DIRECTORY_PICTURES),
                dir(Environment.DIRECTORY_MUSIC),
                dir(Environment.DIRECTORY_MOVIES)
        };
        String[] names = {"Downloads", "Documentos", "Imagens", "Música", "Vídeos"};

        Runnable home = () -> showHome(context, palette, list, crumb, back, homes, names);
        back.setOnClickListener(v -> home.run());
        for (int i = 0; i < names.length; i++) {
            final File folder = homes[i];
            final String name = names[i];
            nav.addView(navItem(context, palette, name, () -> open(context, palette, list, crumb, back, folder, "Início › " + name, home)));
        }
        nav.addView(navItem(context, palette, "Este PC", home));
        nav.addView(navItem(context, palette, "Interno", () -> showStorage(context, palette, list, crumb)));
        home.run();
        return root;
    }

    private static void showHome(Context context, Visuals palette, LinearLayout list, TextView crumb, TextView back, File[] homes, String[] names) {
        crumb.setText("Início");
        back.setVisibility(android.view.View.GONE);
        list.removeAllViews();
        section(context, palette, list, "Pastas");
        for (int i = 0; i < names.length; i++) {
            File folder = homes[i];
            String name = names[i];
            list.addView(row(context, palette, name, () -> open(context, palette, list, crumb, back, folder, "Início › " + name, () ->
                    showHome(context, palette, list, crumb, back, homes, names))));
        }
        section(context, palette, list, "Dispositivos e unidades");
        list.addView(row(context, palette, storageLabel(), null));
    }

    private static void showStorage(Context context, Visuals palette, LinearLayout list, TextView crumb) {
        crumb.setText("Interno");
        list.removeAllViews();
        list.addView(row(context, palette, storageLabel(), null));
    }

    private static void open(Context context, Visuals palette, LinearLayout list, TextView crumb, TextView back, File folder, String title, Runnable home) {
        crumb.setText(title);
        back.setVisibility(android.view.View.VISIBLE);
        list.removeAllViews();
        List<File> children = listDir(folder);
        if (folder == null || !folder.exists()) {
            list.addView(text(context, "Sem permissão para ler esta pasta.", 14, palette.muted, false));
            return;
        }
        if (children.isEmpty()) {
            list.addView(text(context, "Esta pasta está vazia.", 14, palette.muted, false));
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                list.addView(row(context, palette, child.getName(), () ->
                        open(context, palette, list, crumb, back, child, title + " › " + child.getName(), home)));
            } else {
                TextView file = text(context, child.getName(), 14, palette.muted, false);
                file.setPadding(0, Visuals.dp(context, 8), 0, Visuals.dp(context, 8));
                list.addView(file);
            }
        }
    }

    private static List<File> listDir(File folder) {
        ArrayList<File> out = new ArrayList<>();
        if (folder == null) return out;
        try {
            File[] kids = folder.listFiles();
            if (kids == null) return out;
            Arrays.sort(kids, (a, b) -> {
                if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
                return a.getName().compareToIgnoreCase(b.getName());
            });
            for (File kid : kids) {
                if (kid.getName().startsWith(".")) continue;
                out.add(kid);
            }
        } catch (RuntimeException ignored) {
        }
        return out;
    }

    private static String storageLabel() {
        try {
            StatFs fs = new StatFs(Environment.getDataDirectory().getAbsolutePath());
            long total = fs.getTotalBytes();
            long free = fs.getAvailableBytes();
            return String.format(Locale.US, "Interno  %.1f GB livres de %.1f GB", free / 1e9, total / 1e9);
        } catch (RuntimeException e) {
            return "Interno";
        }
    }

    private static File dir(String kind) {
        try {
            return Environment.getExternalStoragePublicDirectory(kind);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static TextView navItem(Context context, Visuals palette, String label, Runnable tap) {
        TextView view = text(context, label, 13, palette.ink, false);
        view.setPadding(Visuals.dp(context, 8), Visuals.dp(context, 10), Visuals.dp(context, 8), Visuals.dp(context, 10));
        view.setOnClickListener(v -> { if (tap != null) tap.run(); });
        return view;
    }

    private static TextView row(Context context, Visuals palette, String label, Runnable tap) {
        TextView view = text(context, label, 14, palette.ink, false);
        view.setBackground(Visuals.round(0xFF2A2A2A, Visuals.dp(context, 8)));
        view.setPadding(Visuals.dp(context, 12), Visuals.dp(context, 12), Visuals.dp(context, 12), Visuals.dp(context, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Visuals.dp(context, 8);
        view.setLayoutParams(lp);
        if (tap != null) view.setOnClickListener(v -> tap.run());
        return view;
    }

    private static void section(Context context, Visuals palette, LinearLayout list, String title) {
        TextView view = text(context, title, 12, palette.muted, true);
        view.setPadding(0, Visuals.dp(context, 8), 0, Visuals.dp(context, 6));
        list.addView(view);
    }

    private static TextView text(Context context, String value, float sp, int color, boolean strong) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        if (strong) view.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        return view;
    }
}
