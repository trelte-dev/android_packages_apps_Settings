package com.android.settings.deviceinfo.aboutphone;

import android.app.ActivityManager;
import android.app.settings.SettingsEnums;
import android.app.usage.StorageStatsManager;
import android.content.Context;
import android.os.Build;
import android.os.storage.StorageManager;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;
import com.android.settings.core.SubSettingLauncher;
import com.android.settings.deviceinfo.firmwareversion.FirmwareVersionSettings;
import com.android.settings.deviceinfo.hardwareinfo.HardwareInfoFragment;
import com.android.settingslib.utils.ThreadUtils;

/** ArdentOS device cards for About phone. The Android card opens the stock Android version page. */
public class ArdentDeviceCardsPreference extends Preference {

    public ArdentDeviceCardsPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.ardent_device_cards);
        setSelectable(false);
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        final Context context = getContext();

        View device = holder.findViewById(R.id.card_device);
        setCard(device, R.drawable.ic_ardent_device,
                R.string.ardent_card_device, ArdentAboutHeaderPreference.deviceName(context), Build.MODEL);
        device.setOnClickListener(v -> new SubSettingLauncher(context)
                .setDestination(HardwareInfoFragment.class.getName())
                .setTitleRes(R.string.model_info)
                .setSourceMetricsCategory(SettingsEnums.DEVICEINFO)
                .launch());

        View android = holder.findViewById(R.id.card_android);
        setCard(android, R.drawable.ic_ardent_android, R.string.ardent_card_android,
                Build.VERSION.RELEASE,
                context.getString(R.string.ardent_patch, Build.VERSION.SECURITY_PATCH));
        android.setOnClickListener(v -> new SubSettingLauncher(context)
                .setDestination(FirmwareVersionSettings.class.getName())
                .setSourceMetricsCategory(SettingsEnums.DEVICEINFO)
                .launch());

        String soc = context.getString(R.string.config_ardent_soc);
        String socDetail = context.getString(R.string.config_ardent_soc_detail);
        setCard(holder.findViewById(R.id.card_processor), R.drawable.ic_ardent_cpu,
                R.string.ardent_card_processor,
                TextUtils.isEmpty(soc) ? Build.SOC_MODEL : soc,
                TextUtils.isEmpty(socDetail)
                        ? context.getString(R.string.ardent_cores, Runtime.getRuntime().availableProcessors())
                        : socDetail);

        setCard(holder.findViewById(R.id.card_battery), R.drawable.ic_ardent_battery,
                R.string.ardent_card_battery,
                context.getString(R.string.config_ardent_battery),
                context.getString(R.string.config_ardent_battery_detail));

        final View memory = holder.findViewById(R.id.card_memory);
        final View storage = holder.findViewById(R.id.card_storage);
        setCard(memory, R.drawable.ic_ardent_memory, R.string.ardent_card_memory, "…", "");
        setCard(storage, R.drawable.ic_ardent_storage, R.string.ardent_card_storage, "…", "");

        // memory and storage go through system services: never on the UI thread
        ThreadUtils.postOnBackgroundThread(() -> {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            context.getSystemService(ActivityManager.class).getMemoryInfo(mi);
            long gb = 1000L * 1000L * 1000L;
            final String ram = context.getString(R.string.ardent_ram, ((mi.totalMem + gb - 1) / gb) + " GB");
            final String ramUsed = context.getString(R.string.ardent_in_use,
                    Formatter.formatShortFileSize(context, mi.totalMem - mi.availMem));

            String total = "", used = "";
            try {
                StorageStatsManager ssm = context.getSystemService(StorageStatsManager.class);
                long t = ssm.getTotalBytes(StorageManager.UUID_DEFAULT);
                long f = ssm.getFreeBytes(StorageManager.UUID_DEFAULT);
                total = Formatter.formatShortFileSize(context, t);
                used = context.getString(R.string.ardent_used, Formatter.formatShortFileSize(context, t - f));
            } catch (Exception ignored) {
            }
            final String storageTotal = total, storageUsed = used;
            ThreadUtils.postOnMainThread(() -> {
                setCard(memory, R.drawable.ic_ardent_memory, R.string.ardent_card_memory, ram, ramUsed);
                setCard(storage, R.drawable.ic_ardent_storage, R.string.ardent_card_storage,
                        storageTotal, storageUsed);
            });
        });
    }

    private void setCard(View card, int icon, int label, CharSequence value, CharSequence sub) {
        ((ImageView) card.findViewById(R.id.card_icon)).setImageResource(icon);
        ((TextView) card.findViewById(R.id.card_label)).setText(label);
        ((TextView) card.findViewById(R.id.card_value)).setText(value);
        TextView subView = card.findViewById(R.id.card_sub);
        subView.setText(sub);
        subView.setVisibility(TextUtils.isEmpty(sub) ? View.GONE : View.VISIBLE);
    }
}
