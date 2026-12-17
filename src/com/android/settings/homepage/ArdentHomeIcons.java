package com.android.settings.homepage;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;

import java.util.HashMap;
import java.util.Map;

/** ArdentOS: puts each Settings home icon in a colored circle. */
final class ArdentHomeIcons {

    private static final Map<String, Integer> HUES = new HashMap<>();
    static {
        HUES.put("top_level_network", 0xFF378ADD);
        HUES.put("top_level_communal", 0xFF1D9E75);
        HUES.put("top_level_connected_devices", 0xFF1D9E75);
        HUES.put("top_level_battery", 0xFF639922);
        HUES.put("top_level_storage", 0xFF1D9E75);
        HUES.put("top_level_sound", 0xFF7F77DD);
        HUES.put("top_level_display", 0xFFEF9F27);
        HUES.put("top_level_wallpaper", 0xFFD4537E);
        HUES.put("top_level_notifications", 0xFFD85A30);
        HUES.put("top_level_apps", 0xFF378ADD);
        HUES.put("top_level_safety_center", 0xFF639922);
        HUES.put("top_level_security", 0xFF639922);
        HUES.put("top_level_privacy", 0xFF7F77DD);
        HUES.put("top_level_location", 0xFF378ADD);
        HUES.put("top_level_emergency", 0xFFE24B4A);
        HUES.put("top_level_accounts", 0xFF7F77DD);
        HUES.put("top_level_accessibility", 0xFF378ADD);
        HUES.put("top_level_system", 0xFF878787);
        HUES.put("top_level_about_device", 0xFFE8502A);
        HUES.put("top_level_support", 0xFF878787);
        // injected from Ardent Parts; its icon arrives after a background load
        HUES.put("dashboard_tile_pref_org.ardentos.parts.ArdentPartsActivity", 0xFFE8502A);
    }

    private ArdentHomeIcons() {
    }

    static void apply(Context context, PreferenceGroup group) {
        float d = context.getResources().getDisplayMetrics().density;
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference p = group.getPreference(i);
            if (p instanceof PreferenceGroup) {
                apply(context, (PreferenceGroup) p);
                continue;
            }
            Integer hue = HUES.get(p.getKey());
            Drawable icon = p.getIcon();
            if (hue == null || icon == null || icon instanceof LayerDrawable) continue;

            int size = Math.round(40 * d);
            ShapeDrawable circle = new ShapeDrawable(new OvalShape());
            circle.getPaint().setColor(hue);
            circle.setIntrinsicWidth(size);
            circle.setIntrinsicHeight(size);

            Drawable glyph = icon.mutate();
            glyph.setTint(Color.WHITE);

            LayerDrawable layered = new LayerDrawable(new Drawable[] {circle, glyph});
            int inset = Math.round(6 * d);
            layered.setLayerInset(1, inset, inset, inset, inset);
            p.setIcon(layered);
        }
    }
}
