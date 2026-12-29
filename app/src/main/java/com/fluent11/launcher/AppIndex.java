package com.fluent11.launcher;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AppIndex {
    private AppIndex() {}

    public static List<AppEntry> load(PackageManager pm) {
        ArrayList<AppEntry> out = new ArrayList<>();
        if (pm == null) return out;
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
            Collator collator = Collator.getInstance(new Locale("pt", "BR"));
            for (ResolveInfo info : list) {
                try {
                    if (info.activityInfo == null) continue;
                    String pkg = info.activityInfo.packageName;
                    if ("com.fluent11.launcher".equals(pkg)) continue;
                    ComponentName component = new ComponentName(pkg, info.activityInfo.name);
                    String label;
                    try {
                        CharSequence raw = info.loadLabel(pm);
                        label = raw == null ? pkg : raw.toString();
                    } catch (Exception e) {
                        label = pkg;
                    }
                    android.graphics.drawable.Drawable icon;
                    try {
                        icon = info.loadIcon(pm);
                    } catch (Exception e) {
                        icon = pm.getDefaultActivityIcon();
                    }
                    out.add(new AppEntry(component, label, icon));
                } catch (Exception ignored) {
                }
            }
            out.sort((a, b) -> {
                String left = a.label == null ? "" : a.label;
                String right = b.label == null ? "" : b.label;
                return collator.compare(left, right);
            });
        } catch (Exception ignored) {
        }
        return out;
    }
}
