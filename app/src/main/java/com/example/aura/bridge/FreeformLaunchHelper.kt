package com.example.aura.bridge

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * Launches Android apps normally or in dynamically centered Nougat Freeform window bounds
 * so windows fit cleanly on both 1280x800 landscape and 800x1280 portrait displays.
 */
object FreeformLaunchHelper {

    fun computeCenteredBounds(context: Context): Rect {
        val dm = context.resources.displayMetrics
        val w = dm.widthPixels.coerceAtLeast(320)
        val h = dm.heightPixels.coerceAtLeast(320)
        val marginX = (w * 0.11f).toInt()
        val marginTop = (h * 0.10f).toInt()
        val marginBottom = (h * 0.10f).toInt()
        return Rect(marginX, marginTop, w - marginX, h - marginBottom)
    }

    fun launch(context: Context, packageName: String, freeform: Boolean): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
                ?: return false
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            if (freeform && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                val opts = ActivityOptions.makeBasic()
                opts.setLaunchBounds(computeCenteredBounds(context))
                context.startActivity(launchIntent, opts.toBundle())
                true
            } else {
                context.startActivity(launchIntent)
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun openAppInfo(context: Context, packageName: String): Boolean {
        return try {
            val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(i)
            true
        } catch (_: Exception) {
            false
        }
    }
}
