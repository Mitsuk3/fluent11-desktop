package com.fluent11.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

public final class WallpaperView extends View {
    private String wallpaperId = "bloom";

    public WallpaperView(Context context) {
        super(context);
    }

    public void setWallpaperId(String wallpaperId) {
        this.wallpaperId = wallpaperId;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        Visuals.drawWallpaper(canvas, getWidth(), getHeight(), wallpaperId);
    }
}
