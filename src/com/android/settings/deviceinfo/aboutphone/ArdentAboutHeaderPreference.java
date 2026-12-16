package com.android.settings.deviceinfo.aboutphone;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemProperties;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.widget.TextView;
import android.widget.Toast;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

/** ArdentOS header for About phone: logo, version, device and an updater shortcut. */
public class ArdentAboutHeaderPreference extends Preference {

    public ArdentAboutHeaderPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.ardent_about_header);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        final Context context = getContext();

        setupTitle(context, (TextView) holder.findViewById(R.id.ardent_title));
        setupAura(context, holder.findViewById(R.id.ardent_glow));

        String version = SystemProperties.get("ro.ardent.version", "");
        String type = SystemProperties.get("ro.ardent.build_type", "");
        if (!TextUtils.isEmpty(type) && !"release".equals(type)) version += "-" + type;
        ((TextView) holder.findViewById(R.id.ardent_version)).setText(context.getString(
                R.string.ardent_version_line, version,
                SystemProperties.get("ro.ardent.codename", "")));
        ((TextView) holder.findViewById(R.id.ardent_device)).setText(deviceName(context));

        holder.findViewById(R.id.ardent_check_updates).setOnClickListener(v -> {
            try {
                Intent intent = new Intent();
                intent.setClassName("org.lineageos.updater", "org.lineageos.updater.UpdatesActivity");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(context, R.string.ardent_updater_missing, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private ObjectAnimator mBreathing;

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    /** "ArdentOS" fading from white into ember amber, with a soft ember glow (fixed brand colors). */
    private static void setupTitle(Context context, TextView title) {
        title.setText("ArdentOS");
        int light = context.getColor(R.color.ardent_text);
        int accent = context.getColor(R.color.ardent_core);
        int glow = context.getColor(R.color.ardent_accent);
        float width = title.getPaint().measureText("ArdentOS");
        float start = title.getPaddingStart();
        title.getPaint().setShader(new LinearGradient(start, 0, start + width, 0,
                new int[] {light, light, accent}, new float[] {0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        float density = context.getResources().getDisplayMetrics().density;
        title.setShadowLayer(14f * density, 0f, 0f, withAlpha(glow, 0xB0));
        title.invalidate();
    }

    /** Ember aura rising from the bottom edge of the card, breathing slowly (fixed brand colors). */
    private void setupAura(Context context, View glowView) {
        int accent = context.getColor(R.color.ardent_accent);
        GradientDrawable aura = new GradientDrawable();
        aura.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        aura.setGradientCenter(0.5f, 1f);
        aura.setColors(new int[] {withAlpha(accent, 0x8C), withAlpha(accent, 0x33), Color.TRANSPARENT});
        // radius follows the card height so the glow fades out before reaching the top
        aura.setGradientRadius(Math.max(glowView.getHeight(), 1) * 0.85f);
        glowView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                aura.setGradientRadius(Math.max(b - t, 1) * 0.85f));
        glowView.setBackground(aura);

        if (mBreathing != null) mBreathing.cancel();
        mBreathing = ObjectAnimator.ofFloat(glowView, View.ALPHA, 0.7f, 1f);
        mBreathing.setDuration(3200);
        mBreathing.setRepeatMode(ValueAnimator.REVERSE);
        mBreathing.setRepeatCount(ValueAnimator.INFINITE);
        mBreathing.start();
    }

    @Override
    public void onDetached() {
        super.onDetached();
        if (mBreathing != null) {
            mBreathing.cancel();
            mBreathing = null;
        }
    }

    static String deviceName(Context context) {
        String name = context.getString(R.string.config_ardent_device_name);
        return TextUtils.isEmpty(name) ? Build.MODEL : name;
    }
}
