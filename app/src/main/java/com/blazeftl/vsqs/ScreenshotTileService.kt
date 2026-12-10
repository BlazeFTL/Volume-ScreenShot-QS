package com.blazeftl.vsqs

import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast

class ScreenshotTileService : TileService() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val prefs = PrefsManager(this)

        if (prefs.useRoot) {
            val app = applicationContext
            Thread {
                if (!ShellUtils.takeRootScreencap(app, prefs.rootMethod, panel = "collapse")) {
                    handler.post { captureWithAccessibility("Root capture failed! Please open app to configure.") }
                }
            }.start()
        } else {
            captureWithAccessibility(
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) "Android 8 and older need Root Capture Mode"
                else "Please enable Accessibility Helper service in the app first!"
            )
        }
    }

    private fun captureWithAccessibility(error: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && ScreenshotAccessibilityService.isEnabled()) {
            ScreenshotAccessibilityService.collapseAndTakeScreenshot()
        } else {
            Toast.makeText(applicationContext, error, Toast.LENGTH_LONG).show()
            launchAndCollapse(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
        }
    }
}
