package com.fluent11.launcher;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public final class ShellState {
    public String theme = "escuro";
    public String wallpaper = "bloom";
    public String accent = "azul";
    public String align = "centro";
    public String bar = "classica";
    public String icon = "medio";
    public String shape = "quadrado";
    public boolean labels = true;
    public boolean widgets = true;
    public boolean search = true;
    public int mica = 74;
    public int corners = 16;
    public String pins = "";
    public String recents = "";

    public static ShellState load(Context context) {
        SharedPreferences p = prefs(context);
        ShellState s = new ShellState();
        s.theme = one(p.getString("theme", s.theme), "escuro", "claro", "bloom", "grafite", "contraste");
        s.wallpaper = one(p.getString("wallpaper", s.wallpaper), "bloom", "aurora", "oceano", "amanhecer", "grafite", "areia");
        s.accent = one(p.getString("accent", s.accent), "azul", "verde", "lima", "pessego", "rosa", "ciano", "vermelho", "gelo");
        s.align = one(p.getString("align", s.align), "centro", "esquerda");
        s.bar = one(p.getString("bar", s.bar), "classica", "flutuante");
        s.icon = one(p.getString("icon", s.icon), "pequeno", "medio", "grande");
        s.shape = one(p.getString("shape", s.shape), "quadrado", "circulo", "limpo");
        s.labels = p.getBoolean("labels", true);
        s.widgets = p.getBoolean("widgets", true);
        s.search = p.getBoolean("search", true);
        s.mica = clamp(p.getInt("mica", 74), 40, 100);
        s.corners = clamp(p.getInt("corners", 16), 8, 28);
        s.pins = p.getString("pins", "");
        s.recents = p.getString("recents", "");
        return s;
    }

    public void save(Context context) {
        prefs(context).edit()
                .putString("theme", theme)
                .putString("wallpaper", wallpaper)
                .putString("accent", accent)
                .putString("align", align)
                .putString("bar", bar)
                .putString("icon", icon)
                .putString("shape", shape)
                .putBoolean("labels", labels)
                .putBoolean("widgets", widgets)
                .putBoolean("search", search)
                .putInt("mica", mica)
                .putInt("corners", corners)
                .putString("pins", pins == null ? "" : pins)
                .putString("recents", recents == null ? "" : recents)
                .commit();
    }

    public void resetVisual() {
        ShellState fresh = new ShellState();
        theme = fresh.theme;
        wallpaper = fresh.wallpaper;
        accent = fresh.accent;
        align = fresh.align;
        bar = fresh.bar;
        icon = fresh.icon;
        shape = fresh.shape;
        labels = fresh.labels;
        widgets = fresh.widgets;
        search = fresh.search;
        mica = fresh.mica;
        corners = fresh.corners;
    }

    public ArrayList<String> pinList() {
        return split(pins);
    }

    public void setPins(List<String> list) {
        pins = join(list);
    }

    public ArrayList<String> recentList() {
        return split(recents);
    }

    public void pushRecent(String key) {
        ArrayList<String> list = recentList();
        list.remove(key);
        list.add(0, key);
        while (list.size() > 8) {
            list.remove(list.size() - 1);
        }
        recents = join(list);
    }

    private static ArrayList<String> split(String raw) {
        ArrayList<String> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        for (String part : raw.split(",")) {
            if (!part.isEmpty()) out.add(part);
        }
        return out;
    }

    private static String join(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(list.get(i));
        }
        return sb.toString();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("fluent11", Context.MODE_PRIVATE);
    }

    private static String one(String value, String... allowed) {
        if (value == null) return allowed[0];
        for (String item : allowed) {
            if (item.equals(value)) return item;
        }
        return allowed[0];
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
