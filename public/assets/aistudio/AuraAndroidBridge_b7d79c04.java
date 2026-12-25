package com.mayank.auradesk;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Build;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.List;

public class AuraAndroidBridge {
    private final MainLauncherActivity activity;

    public AuraAndroidBridge(MainLauncherActivity activity) {
        this.activity = activity;
    }

    @JavascriptInterface
    public String getInstalledAppsJson() {
        JSONArray arr = new JSONArray();
        try {
            PackageManager pm = activity.getPackageManager();
            Intent main = new Intent(Intent.ACTION_MAIN, null);
            main.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> list = pm.queryIntentActivities(main, 0);
            Collections.sort(list, new ResolveInfo.DisplayNameComparator(pm));

            int idx = 0;
            for (ResolveInfo ri : list) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(activity.getPackageName())) continue;
                JSONObject o = new JSONObject();
                o.put("label", ri.loadLabel(pm).toString());
                o.put("packageName", pkg);
                o.put("category", guessCategory(pkg));
                o.put("accent", "#38bdf8");
                o.put("glyph", "app");
                o.put("pinned", idx < 6);
                o.put("iconUrl", "https://appassets.androidplatform.net/app-icon/" + pkg + ".png");
                arr.put(o);
                idx++;
            }
        } catch (Exception ignored) {}
        return arr.toString();
    }

    private String guessCategory(String pkg) {
        String p = pkg.toLowerCase();
        if (p.contains("music") || p.contains("video") || p.contains("youtube") || p.contains("vlc") || p.contains("tigerbeats")) return "Media";
        if (p.contains("book") || p.contains("ncert") || p.contains("anki") || p.contains("note") || p.contains("pdf")) return "Study";
        if (p.contains("settings") || p.contains("vending") || p.contains("clock")) return "System";
        return "Tools";
    }

    @JavascriptInterface
    public boolean launchApp(String packageName, boolean freeform) {
        return FreeformLaunchHelper.launch(activity, packageName, freeform);
    }

    @JavascriptInterface
    public String getSystemStatusJson() {
        JSONObject o = new JSONObject();
        try {
            Intent bat = activity.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            int level = 100;
            boolean charging = false;
            if (bat != null) {
                int raw = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, 100);
                int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                level = Math.round((raw * 100f) / Math.max(1, scale));
                int st = bat.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                charging = st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL;
            }
            ActivityManager am = (ActivityManager) activity.getSystemService(Context.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            long usedMb = 1024;
            long totalMb = 2048;
            if (am != null) {
                am.getMemoryInfo(mi);
                totalMb = mi.totalMem / (1024 * 1024);
                usedMb = (mi.totalMem - mi.availMem) / (1024 * 1024);
            }
            boolean wifiOn = false;
            String ssid = "Offline";
            WifiManager wm = (WifiManager) activity.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null && wm.isWifiEnabled()) {
                wifiOn = true;
                WifiInfo wi = wm.getConnectionInfo();
                if (wi != null && wi.getSSID() != null) ssid = wi.getSSID().replace(""", "");
            }
            o.put("batteryLevel", level);
            o.put("isCharging", charging);
            o.put("wifiConnected", wifiOn);
            o.put("wifiSsid", ssid);
            o.put("ramUsedMb", usedMb);
            o.put("ramTotalMb", totalMb);
            o.put("androidVersion", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
            o.put("deviceModel", Build.MODEL);
        } catch (Exception ignored) {}
        return o.toString();
    }

    @JavascriptInterface
    public void openSystemSettings() {
        Intent i = new Intent(Settings.ACTION_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(i);
    }

    @JavascriptInterface
    public void openHomeSettings() {
        Intent i = new Intent(Settings.ACTION_HOME_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(i);
    }

    @JavascriptInterface
    public void showEmergencyDrawer() {
        activity.runOnUiThread(activity::openNativeEmergencyDrawer);
    }

    @JavascriptInterface
    public String getWallpaperBlurUrl() {
        return "";
    }
}
