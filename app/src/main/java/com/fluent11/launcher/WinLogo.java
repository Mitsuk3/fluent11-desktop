package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

public final class WinLogo extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public WinLogo(Context context) {
        super(context);
        paint.setColor(0xFFFFFFFF);
    }

    public void setMarkColor(int color) {
        paint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float gap = w * 0.1f;
        float size = (Math.min(w, h) - gap) / 2f;
        float radius = size * 0.16f;
        float left = (w - (size * 2f + gap)) / 2f;
        float top = (h - (size * 2f + gap)) / 2f;
        canvas.drawRoundRect(left, top, left + size, top + size, radius, radius, paint);
        canvas.drawRoundRect(left + size + gap, top, left + size + gap + size, top + size, radius, radius, paint);
        canvas.drawRoundRect(left, top + size + gap, left + size, top + size + gap + size, radius, radius, paint);
        canvas.drawRoundRect(left + size + gap, top + size + gap, left + size + gap + size, top + size + gap + size, radius, radius, paint);
    }
}
