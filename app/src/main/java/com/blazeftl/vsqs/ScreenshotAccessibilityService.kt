package com.blazeftl.vsqs

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class ScreenshotAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var instance: ScreenshotAccessibilityService? = null

        private val handler = Handler(Looper.getMainLooper())

        fun isEnabled(): Boolean = instance != null

        fun takeScreenshot(): Boolean {
            val service = instance ?: return false
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                service.performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
        }

        // GLOBAL_ACTION_BACK is deliberately not used: with the shade already closed
        // it navigates back inside the app that is about to be captured.
        @Suppress("DEPRECATION")
        fun collapseNotificationShade(): Boolean {
            val service = instance ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                return service.performGlobalAction(GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
            }
            service.sendBroadcast(Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS))
            return true
        }

        fun collapseAndTakeScreenshot(delayMs: Long = 600L) {
            collapseNotificationShade()
            handler.postDelayed({ takeScreenshot() }, delayMs)
        }

        // A tile long press collapses the panel by itself, so reopen it before capturing.
        fun openQuickSettingsAndTakeScreenshot() {
            handler.postDelayed({
                instance?.performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)
                handler.postDelayed({ takeScreenshot() }, 900L)
            }, 300L)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }
}
