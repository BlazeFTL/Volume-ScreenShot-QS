package com.blazeftl.vsqs

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast

class ScreenshotLongPressActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Long press on any tile of this app lands here, so check which one it was.
        @Suppress("DEPRECATION")
        val tile = intent.getParcelableExtra<ComponentName>(Intent.EXTRA_COMPONENT_NAME)
        if (tile?.className == VolumePanelTileService::class.java.name) {
            runCatching { startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
        } else {
            captureQuickSettings()
        }
        finish()
    }

    private fun captureQuickSettings() {
        val app = applicationContext
        val prefs = PrefsManager(app)
        if (prefs.useRoot) {
            Thread {
                if (!ShellUtils.takeRootScreencap(app, prefs.rootMethod, panel = "expand-settings")) {
                    runOnUiThread { Toast.makeText(app, "Root capture failed!", Toast.LENGTH_SHORT).show() }
                }
            }.start()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && ScreenshotAccessibilityService.isEnabled()) {
            ScreenshotAccessibilityService.openQuickSettingsAndTakeScreenshot()
        } else {
            Toast.makeText(app, "Please enable Accessibility Helper service in the app!", Toast.LENGTH_LONG).show()
        }
    }
}
