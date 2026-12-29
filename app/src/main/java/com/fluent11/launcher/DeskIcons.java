package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class DeskIcons {
    public interface Listener {
        void onEstePc();
        void onBrowser();
        void onSettings();
    }

    private interface Tap {
        void fire(Listener listener);
    }

    private DeskIcons() {}

    public static LinearLayout create(Context context, Visuals palette, Listener listener) {
        int pad = Visuals.dp(context, 16);
        int iconPx = Visuals.dp(context, 48);
        int accent = palette != null ? palette.accent : 0xFF4CC2FF;
        int plate = palette != null ? palette.labelPlate : 0x8A000000;

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        column.setPadding(Visuals.dp(context, 8), pad, Visuals.dp(context, 8), pad);
        column.setBaselineAligned(false);
        column.setClipToPadding(false);

        addItem(column, context, plate, iconPx, "Este PC", new MonitorGlyph(iconPx, accent), Listener::onEstePc, listener, false);
        addItem(column, context, plate, iconPx, "Navegador", new GlobeGlyph(iconPx, accent), Listener::onBrowser, listener, true);
        addItem(column, context, plate, iconPx, "Ajustes", new GearGlyph(iconPx, accent), Listener::onSettings, listener, true);
        return column;
    }

    private static void addItem(LinearLayout column, Context context, int plate, int iconPx, String title,
                                 Drawable glyph, Tap tap, Listener listener, boolean gap) {
        LinearLayout item = new LinearLayout(context);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setClickable(true);
        item.setFocusable(true);
        item.setContentDescription(title);
        int touch = Visuals.dp(context, 4);
        item.setPadding(touch, touch, touch, touch);
        item.setOnClickListener(v -> {
            if (listener != null) tap.fire(listener);
        });

        ImageView icon = new ImageView(context);
        icon.setImageDrawable(glyph);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        item.addView(icon, new LinearLayout.LayoutParams(iconPx, iconPx));

        TextView label = new TextView(context);
        label.setText(title);
        label.setTextColor(0xFFFFFFFF);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        label.setGravity(Gravity.CENTER);
        label.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        label.setMaxLines(2);
        label.setMaxWidth(Visuals.dp(context, 84));
        label.setIncludeFontPadding(false);
        int hp = Visuals.dp(context, 6);
        int vp = Visuals.dp(context, 2);
        label.setPadding(hp, vp, hp, vp);
        label.setBackground(Visuals.round(plate, Visuals.dp(context, 4)));
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        labelLp.topMargin = Visuals.dp(context, 4);
        labelLp.gravity = Gravity.CENTER_HORIZONTAL;
        item.addView(label, labelLp);

        LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        itemLp.gravity = Gravity.CENTER_HORIZONTAL;
        if (gap) itemLp.topMargin = Visuals.dp(context, 14);
        column.addView(item, itemLp);
    }

    private abstract static class Glyph extends Drawable {
        final int size;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Glyph(int size) {
            this.size = Math.max(1, size);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Flat monitor: bezel, screen, neck, and foot. Not a vendor mark. */
    private static final class MonitorGlyph extends Glyph {
        private final int screen;

        MonitorGlyph(int size, int screen) {
            super(size);
            this.screen = screen;
        }

        @Override
        public void draw(Canvas canvas) {
            RectF b = new RectF(getBounds());
            float s = Math.min(b.width(), b.height());
            float ox = b.left + (b.width() - s) / 2f;
            float oy = b.top + (b.height() - s) / 2f;
            float radius = s * 0.08f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFF4F7FB);
            canvas.drawRoundRect(ox + s * 0.08f, oy + s * 0.10f, ox + s * 0.92f, oy + s * 0.68f, radius, radius, paint);

            paint.setColor(screen);
            float inset = s * 0.07f;
            canvas.drawRoundRect(ox + s * 0.08f + inset, oy + s * 0.10f + inset,
                    ox + s * 0.92f - inset, oy + s * 0.68f - inset, radius * 0.55f, radius * 0.55f, paint);

            paint.setColor(0x66FFFFFF);
            canvas.drawRoundRect(ox + s * 0.20f, oy + s * 0.20f, ox + s * 0.62f, oy + s * 0.28f, s * 0.02f, s * 0.02f, paint);

            paint.setColor(0xFFD5DCE6);
            float cx = ox + s / 2f;
            canvas.drawRect(cx - s * 0.05f, oy + s * 0.66f, cx + s * 0.05f, oy + s * 0.82f, paint);
            canvas.drawRoundRect(ox + s * 0.30f, oy + s * 0.80f, ox + s * 0.70f, oy + s * 0.89f, s * 0.04f, s * 0.04f, paint);
        }
    }

    /** Circle globe: ring, meridian, and equator. Not a browser trademark. */
    private static final class GlobeGlyph extends Glyph {
        private final int fill;

        GlobeGlyph(int size, int fill) {
            super(size);
            this.fill = fill;
        }

        @Override
        public void draw(Canvas canvas) {
            RectF b = new RectF(getBounds());
            float s = Math.min(b.width(), b.height());
            float cx = b.centerX();
            float cy = b.centerY();
            float r = s * 0.36f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(fill);
            canvas.drawCircle(cx, cy, r, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, s * 0.045f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(0xFFFFFFFF);
            canvas.drawCircle(cx, cy, r, paint);
            canvas.drawLine(cx, cy - r, cx, cy + r, paint);
            canvas.drawLine(cx - r, cy, cx + r, cy, paint);
            canvas.drawOval(cx - r * 0.48f, cy - r, cx + r * 0.48f, cy + r, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    /** Eight-tooth gear with a hollow hub. */
    private static final class GearGlyph extends Glyph {
        private final int metal;

        GearGlyph(int size, int metal) {
            super(size);
            this.metal = metal;
        }

        @Override
        public void draw(Canvas canvas) {
            RectF b = new RectF(getBounds());
            float s = Math.min(b.width(), b.height());
            float cx = b.centerX();
            float cy = b.centerY();
            float outer = s * 0.46f;
            float root = s * 0.30f;
            float hole = s * 0.13f;
            float toothW = s * 0.16f;

            Path gear = new Path();
            gear.setFillType(Path.FillType.WINDING);
            gear.addCircle(cx, cy, root, Path.Direction.CW);
            RectF tooth = new RectF(cx - toothW / 2f, cy - outer, cx + toothW / 2f, cy - root + s * 0.06f);
            for (int i = 0; i < 8; i++) {
                Path one = new Path();
                one.addRoundRect(tooth, toothW * 0.22f, toothW * 0.22f, Path.Direction.CW);
                Matrix spin = new Matrix();
                spin.setRotate(i * 45f, cx, cy);
                one.transform(spin);
                gear.addPath(one);
            }

            int layer = canvas.saveLayer(b, null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(metal);
            canvas.drawPath(gear, paint);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
            canvas.drawCircle(cx, cy, hole, paint);
            paint.setXfermode(null);
            canvas.restoreToCount(layer);
        }
    }
}
