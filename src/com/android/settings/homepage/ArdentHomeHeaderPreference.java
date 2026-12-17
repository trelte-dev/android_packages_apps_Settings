package com.android.settings.homepage;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemProperties;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

/** ArdentOS: device and version card at the top of the Settings home screen. */
public class ArdentHomeHeaderPreference extends Preference {

    public ArdentHomeHeaderPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.ardent_home_header);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        Context c = getContext();
        String name = c.getString(R.string.config_ardent_device_name);
        ((TextView) holder.findViewById(R.id.ardent_home_device))
                .setText(TextUtils.isEmpty(name) ? Build.MODEL : name);

        String version = SystemProperties.get("ro.ardent.version", "");
        String type = SystemProperties.get("ro.ardent.build_type", "");
        if (!TextUtils.isEmpty(type) && !"release".equals(type)) version += "-" + type;
        ((TextView) holder.findViewById(R.id.ardent_home_version)).setText(c.getString(
                R.string.ardent_home_version, version, SystemProperties.get("ro.ardent.codename", "")));

        holder.findViewById(R.id.ardent_home_card).setOnClickListener(v -> {
            try {
                v.getContext().startActivity(new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS));
            } catch (Exception ignored) {
            }
        });
    }
}
