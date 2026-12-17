package com.android.settings.homepage;

import android.app.usage.StorageStatsManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.storage.StorageManager;
import android.provider.Settings;
import android.text.format.Formatter;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;
import com.android.settingslib.Utils;
import com.android.settingslib.utils.ThreadUtils;

/** ArdentOS: live Wi-Fi / Bluetooth / battery / storage tiles on the Settings home screen. */
public class ArdentHomeTilesPreference extends Preference {

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            notifyChanged();
        }
    };
    private boolean mRegistered;
    private String mStorage;
    private boolean mStorageLoading;

    public ArdentHomeTilesPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.ardent_home_tiles);
        setSelectable(false);
    }

    @Override
    public void onAttached() {
        super.onAttached();
        if (mRegistered) return;
        IntentFilter f = new IntentFilter();
        f.addAction(WifiManager.WIFI_STATE_CHANGED_ACTION);
        f.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        f.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        f.addAction(Intent.ACTION_BATTERY_CHANGED);
        getContext().registerReceiver(mReceiver, f, Context.RECEIVER_NOT_EXPORTED);
        mRegistered = true;
    }

    @Override
    public void onDetached() {
        super.onDetached();
        if (mRegistered) {
            try {
                getContext().unregisterReceiver(mReceiver);
            } catch (IllegalArgumentException ignored) {
            }
            mRegistered = false;
        }
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        Context c = getContext();

        // Wi-Fi
        WifiManager wm = c.getSystemService(WifiManager.class);
        boolean wifiOn = wm != null && wm.isWifiEnabled();
        String wifi = c.getString(wifiOn ? R.string.ardent_tile_on : R.string.ardent_tile_off);
        if (wifiOn) {
            WifiInfo info = wm.getConnectionInfo();
            if (info != null && info.getNetworkId() != -1) {
                String ssid = info.getSSID();
                if (ssid != null && ssid.length() > 1 && ssid.startsWith("\"") && ssid.endsWith("\"")) {
                    ssid = ssid.substring(1, ssid.length() - 1);
                }
                if (ssid != null && !ssid.isEmpty() && !WifiManager.UNKNOWN_SSID.equals(ssid)) wifi = ssid;
            }
        }

        // Bluetooth
        BluetoothManager bm = c.getSystemService(BluetoothManager.class);
        BluetoothAdapter bt = bm != null ? bm.getAdapter() : null;
        boolean btOn = bt != null && bt.isEnabled();

        // Battery (sticky broadcast, no receiver needed)
        String battery = "";
        Intent b = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (b != null) {
            int level = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int pct = scale > 0 ? Math.round(level * 100f / scale) : level;
            int status = b.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            int res = status == BatteryManager.BATTERY_STATUS_FULL ? R.string.ardent_tile_charged
                    : status == BatteryManager.BATTERY_STATUS_CHARGING ? R.string.ardent_tile_charging
                    : R.string.ardent_tile_level;
            battery = c.getString(res, pct);
        }

        // Storage: system service call, loaded once off the UI thread
        if (mStorage == null && !mStorageLoading) {
            mStorageLoading = true;
            ThreadUtils.postOnBackgroundThread(() -> {
                String value = "";
                try {
                    StorageStatsManager ssm = c.getSystemService(StorageStatsManager.class);
                    long total = ssm.getTotalBytes(StorageManager.UUID_DEFAULT);
                    long free = ssm.getFreeBytes(StorageManager.UUID_DEFAULT);
                    value = c.getString(R.string.ardent_tile_storage_value,
                            Formatter.formatShortFileSize(c, total - free),
                            Formatter.formatShortFileSize(c, total));
                } catch (Exception ignored) {
                }
                final String result = value;
                ThreadUtils.postOnMainThread(() -> {
                    mStorage = result;
                    mStorageLoading = false;
                    notifyChanged();
                });
            });
        }

        setTile(holder.findViewById(R.id.tile_wifi), R.drawable.ic_ardent_tile_wifi,
                R.string.ardent_tile_wifi, wifi, wifiOn, Settings.ACTION_WIFI_SETTINGS);
        setTile(holder.findViewById(R.id.tile_bluetooth), R.drawable.ic_ardent_tile_bt,
                R.string.ardent_tile_bluetooth,
                c.getString(btOn ? R.string.ardent_tile_on : R.string.ardent_tile_off),
                btOn, Settings.ACTION_BLUETOOTH_SETTINGS);
        setTile(holder.findViewById(R.id.tile_battery), R.drawable.ic_ardent_tile_battery,
                R.string.ardent_tile_battery, battery, false, Intent.ACTION_POWER_USAGE_SUMMARY);
        setTile(holder.findViewById(R.id.tile_storage), R.drawable.ic_ardent_tile_storage,
                R.string.ardent_tile_storage, mStorage == null ? "…" : mStorage, false,
                Settings.ACTION_INTERNAL_STORAGE_SETTINGS);
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private void setTile(View tile, int icon, int title, CharSequence value, boolean on, String action) {
        Context c = getContext();
        float d = c.getResources().getDisplayMetrics().density;
        int accent = Utils.getColorAttrDefaultColor(c, android.R.attr.colorAccent);
        int primary = Utils.getColorAttrDefaultColor(c, android.R.attr.textColorPrimary);
        int secondary = Utils.getColorAttrDefaultColor(c, android.R.attr.textColorSecondary);
        // text on the accent fill: dark on light accents, white on dark ones
        double lum = (0.299 * Color.red(accent) + 0.587 * Color.green(accent)
                + 0.114 * Color.blue(accent)) / 255;
        int onAccent = lum > 0.6 ? 0xFF1A1A1A : Color.WHITE;

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(22 * d);
        bg.setColor(on ? accent : c.getColor(R.color.ardent_card_themed));
        tile.setBackground(bg);
        tile.setClipToOutline(true);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(on ? withAlpha(onAccent, 0x33) : withAlpha(accent, 0x33));
        tile.findViewById(R.id.tile_circle).setBackground(circle);

        ImageView iv = tile.findViewById(R.id.tile_icon);
        iv.setImageResource(icon);
        iv.setImageTintList(ColorStateList.valueOf(on ? onAccent : accent));

        TextView t = tile.findViewById(R.id.tile_title);
        t.setText(title);
        t.setTextColor(on ? onAccent : primary);
        TextView v = tile.findViewById(R.id.tile_value);
        v.setText(value);
        v.setTextColor(on ? withAlpha(onAccent, 0xCC) : secondary);

        tile.setOnClickListener(view -> {
            try {
                view.getContext().startActivity(new Intent(action));
            } catch (Exception ignored) {
            }
        });
    }
}
