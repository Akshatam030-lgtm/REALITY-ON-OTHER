package dev.kurucan.vision

import android.app.Activity
import android.app.Presentation
import android.hardware.display.DisplayManager
import android.view.MotionEvent
import android.view.Surface
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient

/** A browser on the app's own private virtual display: needs no Shizuku. All work runs on the main thread. */
class WebWindow(private val activity: Activity, url: String, w: Int, h: Int, surface: Surface) {
    private val display = activity.getSystemService(DisplayManager::class.java).createVirtualDisplay(
        "web", w, h, AppWindow.DPI, surface, DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY,
    )
    private val screen = Presentation(activity, display.display)
    private val web = WebView(screen.context)

    init {
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        screen.window?.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
        screen.setContentView(web)
        screen.show()
        web.loadUrl(url)
    }

    fun touch(action: Int, x: Float, y: Float, downTime: Long) = activity.runOnUiThread {
        val e = MotionEvent.obtain(downTime, android.os.SystemClock.uptimeMillis(), action, x, y, 0)
        screen.window?.decorView?.dispatchTouchEvent(e)
        e.recycle()
    }

    fun resize(w: Int, h: Int) = activity.runOnUiThread { display.resize(w, h, AppWindow.DPI) }
    fun setSurface(s: Surface?) = activity.runOnUiThread { display.surface = s }
    fun back() = activity.runOnUiThread { if (web.canGoBack()) web.goBack() }
    fun release() = activity.runOnUiThread {
        screen.dismiss()
        web.destroy()
        display.release()
    }
}
