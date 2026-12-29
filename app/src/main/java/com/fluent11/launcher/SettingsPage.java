package com.fluent11.launcher;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public final class SettingsPage {
    public interface Host {
        void onChanged();
        void requestHome();
        void applyWallpaper();
        void openAndroidSettings();
        void reset();
        void close();
    }

    private SettingsPage() {}

    public static View create(Activity activity, ShellState state, Visuals palette, Host host) {
        int pad = Visuals.dp(activity, 16);
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, Visuals.dp(activity, 28));
        scroll.addView(root);

        TextView back = button(activity, "Voltar", false, palette, state, host::close);
        root.addView(back);
        TextView title = label(activity, "Interface", 28, palette.ink, true);
        title.setPadding(0, Visuals.dp(activity, 8), 0, Visuals.dp(activity, 6));
        root.addView(title);
        root.addView(label(activity, "Isto muda a tela inicial: tema, barra, ícones e papel de parede. Não altera a cara interna dos outros aplicativos.", 14, palette.muted, false));

        root.addView(section(activity, "Tela inicial", palette));
        root.addView(button(activity, "Definir como launcher padrão", true, palette, state, host::requestHome));

        root.addView(section(activity, "Pacotes", palette));
        root.addView(chips(activity, palette, state, new String[][]{
                {"Windows escuro", "escuro"},
                {"Windows claro", "claro"},
                {"Fluent Bloom", "bloom"},
                {"Grafite", "grafite"},
                {"Contraste", "contraste"}
        }, state.theme, id -> {
            applyPack(state, id);
            host.onChanged();
        }));

        root.addView(section(activity, "Tema do chrome", palette));
        root.addView(chips(activity, palette, state, new String[][]{
                {"Escuro", "escuro"},
                {"Claro", "claro"},
                {"Bloom", "bloom"},
                {"Grafite", "grafite"},
                {"Contraste", "contraste"}
        }, state.theme, id -> {
            state.theme = id;
            host.onChanged();
        }));

        root.addView(section(activity, "Papel de parede", palette));
        root.addView(chips(activity, palette, state, new String[][]{
                {"Bloom", "bloom"},
                {"Aurora", "aurora"},
                {"Oceano", "oceano"},
                {"Amanhecer", "amanhecer"},
                {"Grafite", "grafite"},
                {"Areia", "areia"}
        }, state.wallpaper, id -> {
            state.wallpaper = id;
            host.onChanged();
        }));

        root.addView(section(activity, "Cor de destaque", palette));
        root.addView(accentRow(activity, state, palette, host));

        root.addView(section(activity, "Barra de tarefas", palette));
        root.addView(chips(activity, palette, state, new String[][]{
                {"Ícones ao centro", "centro"},
                {"Ícones à esquerda", "esquerda"}
        }, state.align, id -> {
            state.align = id;
            host.onChanged();
        }));
        root.addView(chips(activity, palette, state, new String[][]{
                {"Barra clássica", "classica"},
                {"Barra flutuante", "flutuante"}
        }, state.bar, id -> {
            state.bar = id;
            host.onChanged();
        }));
        root.addView(toggle(activity, "Mostrar pesquisa", state.search, palette, value -> {
            state.search = value;
            host.onChanged();
        }));

        root.addView(section(activity, "Ícones", palette));
        root.addView(chips(activity, palette, state, new String[][]{
                {"Pequenos", "pequeno"},
                {"Médios", "medio"},
                {"Grandes", "grande"}
        }, state.icon, id -> {
            state.icon = id;
            host.onChanged();
        }));
        root.addView(chips(activity, palette, state, new String[][]{
                {"Quadrado", "quadrado"},
                {"Círculo", "circulo"},
                {"Original", "limpo"}
        }, state.shape, id -> {
            state.shape = id;
            host.onChanged();
        }));
        root.addView(toggle(activity, "Mostrar nomes", state.labels, palette, value -> {
            state.labels = value;
            host.onChanged();
        }));

        root.addView(section(activity, "Área de trabalho", palette));
        root.addView(toggle(activity, "Mostrar widgets", state.widgets, palette, value -> {
            state.widgets = value;
            host.onChanged();
        }));
        root.addView(slider(activity, "Cantos", state.corners - 8, 20, palette, value -> {
            state.corners = 8 + value;
            host.onChanged();
        }));
        root.addView(slider(activity, "Vidro (mica)", state.mica - 40, 60, palette, value -> {
            state.mica = 40 + value;
            host.onChanged();
        }));

        root.addView(section(activity, "Sistema", palette));
        root.addView(button(activity, "Aplicar papel de parede no Android", false, palette, state, host::applyWallpaper));
        root.addView(button(activity, "Abrir configurações do Android", false, palette, state, host::openAndroidSettings));
        root.addView(button(activity, "Restaurar visual padrão", false, palette, state, host::reset));
        root.addView(label(activity, "Fluent 11 · launcher nativo · versão 1.0.0\nProjeto independente, sem vínculo com a Microsoft.", 12, palette.muted, false));
        return scroll;
    }

    private static void applyPack(ShellState state, String id) {
        switch (id) {
            case "claro" -> {
                state.theme = "claro";
                state.wallpaper = "amanhecer";
                state.accent = "azul";
                state.align = "centro";
                state.bar = "classica";
                state.corners = 16;
                state.mica = 82;
            }
            case "bloom" -> {
                state.theme = "bloom";
                state.wallpaper = "aurora";
                state.accent = "ciano";
                state.align = "centro";
                state.bar = "flutuante";
                state.corners = 22;
                state.mica = 68;
            }
            case "grafite" -> {
                state.theme = "grafite";
                state.wallpaper = "grafite";
                state.accent = "gelo";
                state.align = "esquerda";
                state.bar = "classica";
                state.corners = 10;
                state.mica = 86;
            }
            case "contraste" -> {
                state.theme = "contraste";
                state.wallpaper = "grafite";
                state.accent = "lima";
                state.align = "esquerda";
                state.bar = "classica";
                state.corners = 8;
                state.mica = 100;
            }
            default -> {
                state.theme = "escuro";
                state.wallpaper = "bloom";
                state.accent = "azul";
                state.align = "centro";
                state.bar = "classica";
                state.corners = 16;
                state.mica = 74;
            }
        }
    }

    private static TextView section(Activity activity, String text, Visuals palette) {
        TextView view = label(activity, text, 13, palette.accent, true);
        view.setPadding(0, Visuals.dp(activity, 18), 0, Visuals.dp(activity, 8));
        return view;
    }

    private static TextView label(Activity activity, String text, float sp, int color, boolean strong) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(strong ? Typeface.create("sans-serif-medium", Typeface.NORMAL) : Typeface.SANS_SERIF);
        return view;
    }

    private static TextView button(Activity activity, String text, boolean primary, Visuals palette, ShellState state, Runnable action) {
        TextView view = label(activity, text, 15, primary ? palette.accentInk : palette.ink, true);
        view.setGravity(Gravity.CENTER);
        int radius = Visuals.dp(activity, state.corners);
        view.setBackground(Visuals.round(primary ? palette.accent : Visuals.withAlpha(palette.ink, 12), radius));
        int h = Visuals.dp(activity, 12);
        view.setPadding(h, h, h, h);
        view.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Visuals.dp(activity, 8);
        view.setLayoutParams(lp);
        return view;
    }

    private interface Pick {
        void onPick(String id);
    }

    private static View chips(Activity activity, Visuals palette, ShellState state, String[][] items, String selected, Pick pick) {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, Visuals.dp(activity, 4));
        scroll.addView(row);
        for (String[] item : items) {
            boolean on = item[1].equals(selected);
            TextView chip = label(activity, item[0], 13, on ? palette.accentInk : palette.ink, true);
            chip.setBackground(Visuals.round(on ? palette.accent : Visuals.withAlpha(palette.ink, 12), Visuals.dp(activity, 999)));
            int p = Visuals.dp(activity, 12);
            chip.setPadding(p, Visuals.dp(activity, 8), p, Visuals.dp(activity, 8));
            chip.setOnClickListener(v -> pick.onPick(item[1]));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = Visuals.dp(activity, 8);
            chip.setLayoutParams(lp);
            row.addView(chip);
        }
        return scroll;
    }

    private static View accentRow(Activity activity, ShellState state, Visuals palette, Host host) {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        scroll.addView(row);
        String[] ids = {"azul", "verde", "lima", "pessego", "rosa", "ciano", "vermelho", "gelo"};
        for (String id : ids) {
            int color = Visuals.accent(id)[0];
            View dot = new View(activity);
            GradientDrawable oval = new GradientDrawable();
            oval.setShape(GradientDrawable.OVAL);
            oval.setColor(color);
            if (id.equals(state.accent)) oval.setStroke(Visuals.dp(activity, 3), palette.ink);
            dot.setBackground(oval);
            int size = Visuals.dp(activity, 36);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.rightMargin = Visuals.dp(activity, 10);
            dot.setLayoutParams(lp);
            dot.setContentDescription(id);
            dot.setOnClickListener(v -> {
                state.accent = id;
                host.onChanged();
            });
            row.addView(dot);
        }
        return scroll;
    }

    private static View toggle(Activity activity, String text, boolean checked, Visuals palette, BoolPick pick) {
        Switch view = new Switch(activity);
        view.setText(text);
        view.setTextColor(palette.ink);
        view.setChecked(checked);
        view.setPadding(0, Visuals.dp(activity, 10), 0, Visuals.dp(activity, 6));
        view.setOnCheckedChangeListener((button, value) -> pick.onPick(value));
        return view;
    }

    private interface BoolPick {
        void onPick(boolean value);
    }

    private static View slider(Activity activity, String caption, int progress, int max, Visuals palette, IntPick pick) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(label(activity, caption, 14, palette.ink, false));
        SeekBar bar = new SeekBar(activity);
        bar.setMax(max);
        bar.setProgress(progress);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int value, boolean fromUser) {}
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) { pick.onPick(seekBar.getProgress()); }
        });
        box.addView(bar);
        return box;
    }

    private interface IntPick {
        void onPick(int value);
    }

    @SuppressWarnings("unused")
    private static void ellipsize(TextView view) {
        view.setEllipsize(TextUtils.TruncateAt.END);
    }
}
