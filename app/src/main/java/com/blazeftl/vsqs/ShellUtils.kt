package com.blazeftl.vsqs

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Environment
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShellUtils {

    private const val TAG = "ShellUtils"

    // Output is drained before waitFor() so a chatty command cannot block the process.
    private fun su(script: String): Pair<Int, String> = try {
        val process = ProcessBuilder("su").redirectErrorStream(true).start()
        process.outputStream.bufferedWriter().use { it.write("$script\nexit\n") }
        val output = process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor() to output
    } catch (t: Throwable) {
        Log.e(TAG, "su failed", t)
        -1 to ""
    }

    fun isRootAvailable(): Boolean {
        val (code, output) = su("id")
        return code == 0 && output.contains("uid=0")
    }

    fun runRootCommand(command: String): Boolean = su(command).first == 0

    /**
     * @param method "screencap" writes a PNG, "keyevent" presses the system screenshot key.
     * @param panel optional `cmd statusbar` action to run first ("collapse" or "expand-settings").
     */
    fun takeRootScreencap(context: Context, method: String, panel: String? = null): Boolean {
        val prepare = if (panel != null) "cmd statusbar $panel\nsleep 0.8\n" else ""

        if (method == "keyevent") {
            return runRootCommand(prepare + "input keyevent 120") // KEYCODE_SYSRQ
        }

        val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Screenshots")
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())
        val path = File(dir, "Screenshot_$stamp.png").absolutePath

        val script = prepare +
            "mkdir -p '${dir.absolutePath}'\n" +
            "screencap -p '$path' && [ -s '$path' ] || exit 1\n" +
            "am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d 'file://$path' >/dev/null 2>&1 || true"

        if (!runRootCommand(script)) return false

        MediaScannerConnection.scanFile(context.applicationContext, arrayOf(path), arrayOf("image/png"), null)
        return true
    }
}
