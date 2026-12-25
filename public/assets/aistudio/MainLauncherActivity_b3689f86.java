package com.mayank.auradesk;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.WebViewAssetLoader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bulletproof Zero-Brick Launcher Activity for Lenovo TAB4 10 (TB-X304L, API 25, 2GB RAM).
 * Includes a 100% Native Emergency App Drawer fallback so the user can NEVER be locked out.
 */
public class MainLauncherActivity extends AppCompatActivity {
    private WebView webView;
    private AppIconPathHandler iconPathHandler;
    private boolean pageLoaded = false;
    private final Handler watchdog = new Handler(Looper.getMainLooper());

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#070B14"));
        setContentView(root);

        iconPathHandler = new AppIconPathHandler(this);
        final WebViewAssetLoader assetLoader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .addPathHandler("/app-icon/", iconPathHandler)
                .build();

        try {
            webView = new WebView(this);
            webView.setBackgroundColor(Color.parseColor("#070B14"));
            WebSettings s = webView.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setAllowFileAccess(false);
            s.setAllowContentAccess(false);
            s.setCacheMode(WebSettings.LOAD_DEFAULT);

            webView.addJavascriptInterface(new AuraAndroidBridge(this), "AuraAndroidBridge");
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                    return assetLoader.shouldInterceptRequest(request.getUrl());
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    pageLoaded = true;
                    watchdog.removeCallbacksAndMessages(null);
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError err) {
                    if (req != null && req.isForMainFrame()) {
                        openNativeEmergencyDrawer();
                    }
                }

                @RequiresApi(api = Build.VERSION_CODES.O)
                @Override
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    openNativeEmergencyDrawer();
                    return true;
                }
            });

            root.addView(webView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));

            webView.loadUrl("https://appassets.androidplatform.net/assets/index.html");

            // 6-second failsafe watchdog: if WebView hangs on older firmware, open native drawer
            watchdog.postDelayed(() -> {
                if (!pageLoaded && !isFinishing()) {
                    openNativeEmergencyDrawer();
                }
            }, 6000);
        } catch (Throwable t) {
            // If WebView package itself is missing/corrupted, immediately open native failsafe drawer
            openNativeEmergencyDrawer();
        }
    }

    /**
     * 100% Pure-Native Android Emergency App Drawer (Zero WebView dependency).
     */
    public void openNativeEmergencyDrawer() {
        PackageManager pm = getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN, null);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(main, 0);
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(pm));

        final List<String> labels = new ArrayList<>();
        final List<String> pkgs = new ArrayList<>();
        for (ResolveInfo ri : apps) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            labels.add(ri.loadLabel(pm).toString());
            pkgs.add(pkg);
        }

        ListView lv = new ListView(this);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("AURA Failsafe Native Launcher")
                .setView(lv)
                .setPositiveButton("Android Settings", (d, w) -> startActivity(new Intent(Settings.ACTION_SETTINGS)))
                .setNeutralButton("Switch Home", (d, w) -> startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)))
                .setNegativeButton("Close", null)
                .create();

        lv.setOnItemClickListener((parent, view, pos, id) -> {
            FreeformLaunchHelper.launch(this, pkgs.get(pos), false);
            dialog.dismiss();
        });
        dialog.show();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    public void onBackPressed() {
        // Home launchers never exit on Back; forward Escape to close open sheets
        if (webView != null) {
            webView.evaluateJavascript("window.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape'}));", null);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            openNativeEmergencyDrawer();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level >= TRIM_MEMORY_RUNNING_LOW && iconPathHandler != null) {
            iconPathHandler.evictAll();
        }
    }
}
