package com.example.globoauto

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent

class GameAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var running = false

    private val loop = object : Runnable {
        override fun run() {
            val prefs = getSharedPreferences("bot", MODE_PRIVATE)

            if (!prefs.getBoolean("running", false)) {
                running = false
                return
            }

            running = true
            captureScreen()
            handler.postDelayed(this, 450)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(loop)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        handler.removeCallbacks(loop)
    }

    private fun captureScreen() {
        takeScreenshot(
            Display.DEFAULT_DISPLAY,
            mainExecutor,
            object : TakeScreenshotCallback {
                override fun onSuccess(result: ScreenshotResult) {
                    val buffer = result.hardwareBuffer
                    val bitmap = Bitmap.wrapHardwareBuffer(
                        buffer,
                        result.colorSpace
                    )

                    if (bitmap != null) {
                        val direction = GameVision.analyze(bitmap)
                        if (direction != 0) {
                            movePlayer(direction)
                        }
                    }

                    buffer.close()
                }

                override fun onFailure(errorCode: Int) {}
            }
        )
    }

    private fun movePlayer(direction: Int) {
        val metrics = resources.displayMetrics
        val x = metrics.widthPixels / 2f
        val y = metrics.heightPixels * 0.78f
        val targetX = if (direction < 0) {
            metrics.widthPixels * 0.27f
        } else {
            metrics.widthPixels * 0.73f
        }

        val path = Path().apply {
            moveTo(x, y)
            lineTo(targetX, y)
        }

        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(path, 0, 170)
            )
            .build()

        dispatchGesture(gesture, null, null)
    }
}
