package com.fluent11.launcher;

import android.app.Activity;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class SettingsDesk {
    private SettingsDesk() {}

    public static android.view.View create(Activity activity, ShellState state, Visuals palette, SettingsPage.Host host) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(0xFF1B1B1B);

        LinearLayout nav = new LinearLayout(activity);
        nav.setOrientation(LinearLayout.VERTICAL);
        nav.setBackgroundColor(0xFF171717);
        nav.setPadding(Visuals.dp(activity, 8), Visuals.dp(activity, 12), Visuals.dp(activity, 8), Visuals.dp(activity, 8));
        root.addView(nav, new LinearLayout.LayoutParams(Visuals.dp(activity, 210), LinearLayout.LayoutParams.MATCH_PARENT));

        TextView who = text(activity, "Este aparelho", 14, palette.ink, true);
        who.setPadding(Visuals.dp(activity, 10), Visuals.dp(activity, 4), 0, 0);
        nav.addView(who);
        TextView sub = text(activity, "Conta local", 12, palette.muted, false);
        sub.setPadding(Visuals.dp(activity, 10), 0, 0, Visuals.dp(activity, 10));
        nav.addView(sub);

        FrameLayout right = new FrameLayout(activity);
        root.addView(right, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

        String[] ids = {"sistema", "bluetooth", "personalizar", "aplicativos", "contas", "hora", "privacidade"};
        String[] labels = {
                "Sistema", "Bluetooth e dispositivos", "Personalizar", "Aplicativos",
                "Contas", "Hora e idioma", "Privacidade e segurança"
        };
        TextView[] buttons = new TextView[ids.length];
        for (int i = 0; i < ids.length; i++) {
            final String id = ids[i];
            TextView button = text(activity, labels[i], 13, palette.ink, false);
            button.setPadding(Visuals.dp(activity, 10), Visuals.dp(activity, 10), Visuals.dp(activity, 8), Visuals.dp(activity, 10));
            int index = i;
            button.setOnClickListener(v -> {
                show(activity, state, palette, host, right, id);
                paintNav(activity, palette, buttons, index);
            });
            buttons[i] = button;
            nav.addView(button);
        }
        paintNav(activity, palette, buttons, 0);
        show(activity, state, palette, host, right, "sistema");
        return root;
    }

    private static void paintNav(Activity activity, Visuals palette, TextView[] buttons, int selected) {
        for (int i = 0; i < buttons.length; i++) {
            if (i == selected) {
                buttons[i].setBackground(Visuals.round(0xFF2A2A2A, Visuals.dp(activity, 6)));
                buttons[i].setTextColor(palette.accent);
            } else {
                buttons[i].setBackgroundColor(0x00000000);
                buttons[i].setTextColor(palette.ink);
            }
        }
    }

    private static void show(Activity activity, ShellState state, Visuals palette, SettingsPage.Host host, FrameLayout right, String id) {
        right.removeAllViews();
        if ("personalizar".equals(id)) {
            right.addView(SettingsPage.create(activity, state, palette, host));
            return;
        }
        ScrollView scroll = new ScrollView(activity);
        LinearLayout page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        int pad = Visuals.dp(activity, 18);
        page.setPadding(pad, pad, pad, pad);
        scroll.addView(page);
        right.addView(scroll);

        EditText search = new EditText(activity);
        search.setHint("Buscar uma configuração");
        search.setHintTextColor(palette.muted);
        search.setTextColor(palette.ink);
        search.setBackground(Visuals.round(0xFF2A2A2A, Visuals.dp(activity, 16)));
        search.setPadding(Visuals.dp(activity, 14), Visuals.dp(activity, 8), Visuals.dp(activity, 14), Visuals.dp(activity, 8));
        search.setSingleLine(true);
        page.addView(search);

        String title = switch (id) {
            case "bluetooth" -> "Bluetooth e dispositivos";
            case "aplicativos" -> "Aplicativos";
            case "contas" -> "Contas";
            case "hora" -> "Hora e idioma";
            case "privacidade" -> "Privacidade e segurança";
            default -> "Sistema";
        };
        TextView heading = text(activity, title, 22, palette.ink, true);
        heading.setPadding(0, Visuals.dp(activity, 14), 0, Visuals.dp(activity, 10));
        page.addView(heading);

        switch (id) {
            case "bluetooth" -> {
                page.addView(card(activity, palette, "Bluetooth", "Interruptor visual. O rádio continua o do Android."));
                page.addView(card(activity, palette, "Mouse", "Configurar clique"));
                page.addView(card(activity, palette, "Impressora", "Nenhuma impressora"));
            }
            case "aplicativos" -> {
                page.addView(card(activity, palette, "Aplicativos instalados", "Os apps aparecem no menu Iniciar"));
                page.addView(card(activity, palette, "Pacote de ícones", "Ícones do próprio Android"));
            }
            case "contas" -> {
                page.addView(card(activity, palette, "Este aparelho", "Conta local"));
                page.addView(card(activity, palette, "Administrador", "Este aparelho"));
            }
            case "hora" -> page.addView(card(activity, palette, "Agora",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy HH:mm", new Locale("pt", "BR")))));
            case "privacidade" -> {
                page.addView(card(activity, palette, "Permissões", "As permissões continuam as do Android."));
                TextView button = text(activity, "Ajustes do Android", 14, palette.accent, true);
                button.setPadding(0, Visuals.dp(activity, 8), 0, 0);
                button.setOnClickListener(v -> { if (host != null) host.openAndroidSettings(); });
                page.addView(button);
            }
            default -> {
                page.addView(card(activity, palette, "Tela", "Paisagem, como um computador"));
                page.addView(card(activity, palette, "Som", "Volume pelo botão do aparelho"));
                page.addView(card(activity, palette, "Armazenamento", "Veja no Explorador"));
                page.addView(card(activity, palette, "Multitarefa", "Janelas em cima da área de trabalho"));
                TextView home = card(activity, palette, "Lançador padrão", "Escolha a tela inicial padrão");
                home.setOnClickListener(v -> { if (host != null) host.requestHome(); });
                page.addView(home);
                TextView about = card(activity, palette, "Sobre", "Especificações do aparelho");
                about.setOnClickListener(v -> { if (host != null) host.openAndroidSettings(); });
                page.addView(about);
                page.addView(text(activity, "Este produto não é afiliado à Microsoft.", 12, palette.muted, false));
            }
        }
    }

    private static TextView card(Activity activity, Visuals palette, String title, String subtitle) {
        TextView view = new TextView(activity);
        view.setText(title + "\n" + subtitle);
        view.setTextColor(palette.ink);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setLineSpacing(Visuals.dp(activity, 2), 1f);
        view.setBackground(Visuals.round(0xFF2A2A2A, Visuals.dp(activity, 8)));
        view.setPadding(Visuals.dp(activity, 12), Visuals.dp(activity, 12), Visuals.dp(activity, 12), Visuals.dp(activity, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Visuals.dp(activity, 8);
        view.setLayoutParams(lp);
        return view;
    }

    private static TextView text(Activity activity, String value, float sp, int color, boolean strong) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);
        if (strong) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }
}
