package com.mayank.auradesk;

import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Build;

public final class FreeformLaunchHelper {
    private FreeformLaunchHelper() {}

    public static boolean launch(Context context, String packageName, boolean freeform) {
        try {
            Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launchIntent == null) return false;
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            if (freeform && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                ActivityOptions opts = ActivityOptions.makeBasic();
                opts.setLaunchBounds(new Rect(140, 80, 1140, 720));
                context.startActivity(launchIntent, opts.toBundle());
                return true;
            }
            context.startActivity(launchIntent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
