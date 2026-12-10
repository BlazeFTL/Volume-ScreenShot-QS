package com.blazeftl.vsqs

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class VolumePanelTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val app = applicationContext
        when {
            ScreenshotAccessibilityService.collapseNotificationShade() -> app.showVolumePanel()
            PrefsManager(this).useRoot -> Thread {
                ShellUtils.runRootCommand("cmd statusbar collapse")
                app.showVolumePanel()
            }.start()
            // No helper available: launching an invisible activity closes the panel.
            !isLocked -> launchAndCollapse(Intent(this, VolumeActivity::class.java))
            else -> app.showVolumePanel()
        }
    }
}

class VolumeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showVolumePanel()
        finish()
    }
}
