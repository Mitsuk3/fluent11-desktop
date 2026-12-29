package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;

public final class Visuals {
    public final boolean light;
    public final boolean contrast;
    public final int ink;
    public final int muted;
    public final int surface;
    public final int taskbar;
    public final int widget;
    public final int line;
    public final int accent;
    public final int accentInk;
    public final int scrim;
    public final int labelPlate;

    private Visuals(boolean light, boolean contrast, int ink, int surfaceRgb, int taskbarRgb, int widgetRgb,
                    int accent, int accentInk, int mica) {
        this.light = light;
        this.contrast = contrast;
        this.ink = ink;
        this.muted = withAlpha(ink, light ? 68 : 72);
        this.accent = accent;
        this.accentInk = accentInk;
        if (contrast) {
            this.surface = 0xFF000000;
            this.taskbar = 0xFF000000;
            this.widget = 0xFF000000;
            this.line = 0xFFFFFFFF;
            this.scrim = 0xCC000000;
        } else {
            this.surface = withAlpha(surfaceRgb, mica);
            this.taskbar = withAlpha(taskbarRgb, Math.min(92, mica + 6));
            this.widget = withAlpha(widgetRgb, Math.max(36, mica - 28));
            this.line = withAlpha(ink, light ? 18 : 28);
            this.scrim = 0x66000000;
        }
        this.labelPlate = 0x8A000000;
    }

    public static Visuals palette(ShellState state) {
        int[] accent = accent(state.accent);
        return switch (state.theme) {
            case "claro" -> new Visuals(true, false, 0xFF1C1C1C, 0xFFFFFFFF, 0xFFF4F4F4, 0xFFFFFFFF, accent[0], accent[1], state.mica);
            case "bloom" -> new Visuals(false, false, 0xFFF4F7FF, 0xFF1C2440, 0xFF10162A, 0xFF243058, accent[0], accent[1], state.mica);
            case "grafite" -> new Visuals(false, false, 0xFFECECEC, 0xFF161616, 0xFF0C0C0C, 0xFF1A1A1A, accent[0], accent[1], state.mica);
            case "contraste" -> new Visuals(false, true, 0xFFFFFFFF, 0xFF000000, 0xFF000000, 0xFF000000, accent[0], accent[1], 100);
            default -> new Visuals(false, false, 0xFFF3F3F3, 0xFF2C2C2C, 0xFF1C1C1C, 0xFF242424, accent[0], accent[1], state.mica);
        };
    }

    public static int[] accent(String id) {
        return switch (id) {
            case "verde" -> new int[]{0xFF5DCE73, 0xFF06210F};
            case "lima" -> new int[]{0xFFD2EE6A, 0xFF1C2604};
            case "pessego" -> new int[]{0xFFFFB38A, 0xFF2A1206};
            case "rosa" -> new int[]{0xFFFF8FB8, 0xFF2A0614};
            case "ciano" -> new int[]{0xFF7AEFE3, 0xFF04221F};
            case "vermelho" -> new int[]{0xFFFF6B6B, 0xFF2A0606};
            case "gelo" -> new int[]{0xFFD6E2F0, 0xFF101820};
            default -> new int[]{0xFF4CC2FF, 0xFF042433};
        };
    }

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static int withAlpha(int color, int alphaPercent) {
        int a = Math.round(255f * (Math.max(0, Math.min(100, alphaPercent)) / 100f));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    public static GradientDrawable round(int color, float radiusPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radiusPx);
        return drawable;
    }

    public static GradientDrawable roundStroke(int color, int stroke, float radiusPx, int strokePx) {
        GradientDrawable drawable = round(color, radiusPx);
        drawable.setStroke(strokePx, stroke);
        return drawable;
    }

    public static void drawWallpaper(Canvas canvas, int w, int h, String id) {
        int top;
        int bottom;
        int bloomA;
        int bloomB;
        boolean light;
        switch (id) {
            case "aurora" -> {
                top = 0xFF0C1A18; bottom = 0xFF081018; bloomA = 0xCC1FA38A; bloomB = 0x99345AD0; light = false;
            }
            case "oceano" -> {
                top = 0xFF0A2744; bottom = 0xFF06121C; bloomA = 0xCC2E8BC7; bloomB = 0x88102840; light = false;
            }
            case "amanhecer" -> {
                top = 0xFFF6E6D8; bottom = 0xFF8FB4D6; bloomA = 0xDDFFB089; bloomB = 0xAAFFFFFF; light = true;
            }
            case "grafite" -> {
                top = 0xFF2A2A2A; bottom = 0xFF0E0E0E; bloomA = 0x66404040; bloomB = 0x44181818; light = false;
            }
            case "areia" -> {
                top = 0xFFE7D7C3; bottom = 0xFFC8B59A; bloomA = 0xCCFFE7C2; bloomB = 0x88FFFFFF; light = true;
            }
            default -> {
                top = 0xFF102033; bottom = 0xFF070E16; bloomA = 0xCC1C6CA8; bloomB = 0x996B4C9A; light = false;
            }
        }
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, 0, h, top, bottom, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(new RadialGradient(w * 0.12f, h * 0.02f, Math.max(w, h) * 0.72f, bloomA, 0x00000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(new RadialGradient(w * 0.96f, h * 0.16f, Math.max(w, h) * 0.62f, bloomB, 0x00000000, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        if (!light) {
            paint.setShader(new RadialGradient(w / 2f, h / 2f, Math.max(w, h) * 0.72f, 0x00000000, 0x66000000, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
        }
        paint.setShader(null);
    }

    public static Bitmap renderWallpaper(int w, int h, String id) {
        int width = Math.max(32, w);
        int height = Math.max(32, h);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        drawWallpaper(new Canvas(bitmap), width, height, id);
        return bitmap;
    }
}
