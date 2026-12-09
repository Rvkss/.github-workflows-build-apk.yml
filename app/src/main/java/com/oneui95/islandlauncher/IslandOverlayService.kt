package com.oneui95.islandlauncher

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager

class IslandOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var binder: IslandBinder? = null

    private val stateListener: () -> Unit = {
        overlayView?.post { binder?.render() }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        overlayView = LayoutInflater.from(this).inflate(R.layout.view_dynamic_island, null)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = (Prefs.getIslandOffsetDp(this@IslandOverlayService) * resources.displayMetrics.density).toInt()
        }

        binder = IslandBinder(this, overlayView!!)
        binder?.render()
        IslandState.addListener(stateListener)
        windowManager?.addView(overlayView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        IslandState.removeListener(stateListener)
        overlayView?.let { windowManager?.removeView(it) }
        overlayView = null
    }
}
