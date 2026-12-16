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

        SpannableString title = new SpannableString("ArdentOS");
        title.setSpan(new ForegroundColorSpan(context.getColor(R.color.ardent_core)),
                6, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) holder.findViewById(R.id.ardent_title)).setText(title);

        String version = SystemProperties.get("ro.ardent.version", "");
        String type = SystemProperties.get("ro.ardent.build_type", "");
        if (!TextUtils.isEmpty(type) && !"release".equals(type)) version += "-" + type;
        ((TextView) holder.findViewById(R.id.ardent_version)).setText(context.getString(
                R.string.ardent_version_line, version,
                SystemProperties.get("ro.ardent.codename", ""), Build.VERSION.RELEASE));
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

    static String deviceName(Context context) {
        String name = context.getString(R.string.config_ardent_device_name);
        return TextUtils.isEmpty(name) ? Build.MODEL : name;
    }
}
