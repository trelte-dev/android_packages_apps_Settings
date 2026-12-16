package com.android.settings.deviceinfo.aboutphone;

import android.app.Activity;
import android.app.settings.SettingsEnums;
import android.content.Context;
import android.content.Intent;
import android.content.pm.UserInfo;
import android.os.Bundle;
import android.os.UserManager;
import android.view.View;
import com.android.settings.R;
import com.android.settings.Utils;
import com.android.settings.dashboard.DashboardFragment;
import com.android.settings.deviceinfo.BluetoothAddressPreferenceController;
import com.android.settings.deviceinfo.BuildNumberPreferenceController;
import com.android.settings.deviceinfo.DeviceNamePreferenceController;
import com.android.settings.deviceinfo.FccEquipmentIdPreferenceController;
import com.android.settings.deviceinfo.FeedbackPreferenceController;
import com.android.settings.deviceinfo.IpAddressPreferenceController;
import com.android.settings.deviceinfo.ManualPreferenceController;
import com.android.settings.deviceinfo.RegulatoryInfoPreferenceController;
import com.android.settings.deviceinfo.SafetyInfoPreferenceController;
import com.android.settings.deviceinfo.UptimePreferenceController;
import com.android.settings.deviceinfo.WifiMacAddressPreferenceController;
import com.android.settings.deviceinfo.imei.ImeiInfoPreferenceController;
import com.android.settings.deviceinfo.simstatus.EidStatus;
import com.android.settings.deviceinfo.simstatus.SimEidPreferenceController;
import com.android.settings.deviceinfo.simstatus.SimStatusPreferenceController;
import com.android.settings.deviceinfo.simstatus.SlotSimStatus;
import com.android.settings.search.BaseSearchIndexProvider;
import com.android.settings.widget.EntityHeaderController;
import com.android.settingslib.core.AbstractPreferenceController;
import com.android.settingslib.core.lifecycle.Lifecycle;
import com.android.settingslib.search.SearchIndexable;
import com.android.settingslib.widget.LayoutPreference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** ArdentOS: SIM, IMEI, addresses and uptime, moved out of About phone. */
public class ArdentStatusFragment extends DashboardFragment {
    private static final String TAG = "ArdentStatus";

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.DEVICEINFO;
    }

    @Override
    protected String getLogTag() {
        return TAG;
    }

    @Override
    protected int getPreferenceScreenResId() {
        return R.xml.ardent_status;
    }

    @Override
    protected List<AbstractPreferenceController> createPreferenceControllers(Context context) {
        final List<AbstractPreferenceController> controllers = new ArrayList<>();
        final ExecutorService executor = Executors.newSingleThreadExecutor();
        final SlotSimStatus slotSimStatus = new SlotSimStatus(context, executor, getLifecycle());

        controllers.add(new IpAddressPreferenceController(context, getSettingsLifecycle()));
        controllers.add(new WifiMacAddressPreferenceController(context, getSettingsLifecycle()));
        controllers.add(new BluetoothAddressPreferenceController(context, getSettingsLifecycle()));
        controllers.add(new UptimePreferenceController(context, getSettingsLifecycle()));

        Consumer<String> imeiInfoList = imeiKey -> {
            ImeiInfoPreferenceController imeiRecord =
                    new ImeiInfoPreferenceController(context, imeiKey);
            imeiRecord.init(this, slotSimStatus);
            controllers.add(imeiRecord);
        };
        imeiInfoList.accept(ImeiInfoPreferenceController.DEFAULT_KEY);

        for (int slotIndex = 0; slotIndex < slotSimStatus.size(); slotIndex++) {
            SimStatusPreferenceController slotRecord = new SimStatusPreferenceController(
                    context, slotSimStatus.getPreferenceKey(slotIndex));
            slotRecord.init(this, slotSimStatus);
            controllers.add(slotRecord);
            imeiInfoList.accept(ImeiInfoPreferenceController.DEFAULT_KEY + (1 + slotIndex));
        }

        EidStatus eidStatus = new EidStatus(slotSimStatus, context, executor);
        SimEidPreferenceController simEid = new SimEidPreferenceController(context, "eid_info");
        simEid.init(slotSimStatus, eidStatus);
        controllers.add(simEid);

        executor.shutdown();
        return controllers;
    }

    // ArdentOS: card style
    @Override
    protected androidx.recyclerview.widget.RecyclerView.Adapter onCreateAdapter(
            androidx.preference.PreferenceScreen screen) {
        com.android.settings.deviceinfo.aboutphone.ArdentCardStyle.styleCategories(screen);
        return super.onCreateAdapter(screen);
    }

    @Override
    public void onViewCreated(android.view.View view, android.os.Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        com.android.settings.deviceinfo.aboutphone.ArdentCardStyle.attach(getListView());
    }
}
