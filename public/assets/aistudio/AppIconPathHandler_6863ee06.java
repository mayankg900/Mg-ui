package com.mayank.auradesk;

import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.util.LruCache;
import android.webkit.WebResourceResponse;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.webkit.WebViewAssetLoader;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public class AppIconPathHandler implements WebViewAssetLoader.PathHandler {
    private static final int ICON_PX = 72; // Optimal mdpi/hdpi size for 2GB RAM TB-X304L
    private final PackageManager pm;
    private final LruCache<String, byte[]> cache = new LruCache<>(64);

    public AppIconPathHandler(Context context) {
        this.pm = context.getApplicationContext().getPackageManager();
    }

    public void evictAll() {
        cache.evictAll();
    }

    @Nullable
    @Override
    public WebResourceResponse handle(@NonNull String path) {
        if (!path.endsWith(".png")) return null;
        String pkg = path.substring(0, path.length() - 4);
        byte[] bytes = cache.get(pkg);
        if (bytes == null) {
            bytes = renderIconPng(pkg);
            if (bytes != null) cache.put(pkg, bytes);
        }
        if (bytes == null) return null;
        return new WebResourceResponse("image/png", null, new ByteArrayInputStream(bytes));
    }

    private byte[] renderIconPng(String pkg) {
        try {
            Drawable d = pm.getApplicationIcon(pkg);
            Bitmap bmp = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bmp);
            d.setBounds(0, 0, ICON_PX, ICON_PX);
            d.draw(c);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.PNG, 90, out);
            bmp.recycle();
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }
}
