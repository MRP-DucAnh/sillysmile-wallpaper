package com.afica.wallpaper.utils.video

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import java.io.File

class ViewToVideoRecorder(
    private val activity: Activity,
    private val view: View,
    private val durationMs: Long = 5000,
    private val fps: Int = 30
) {
    private val outputFile = File(
        activity.getExternalFilesDir(null),
        "recorded_background_${System.currentTimeMillis()}.mp4"
    )

    fun startRecording(onFinish: (File) -> Unit) {
        view.post {
            val width = view.width
            val height = view.height
            val totalFrames = (durationMs / (1000 / fps)).toInt()
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

            val encoder = SurfaceVideoEncoder(width, height, fps, outputFile)
            encoder.start()

            val handler = Handler(Looper.getMainLooper())
            var frameIndex = 0

            // Lấy vị trí của view trong cửa sổ
            val location = IntArray(2)
            view.getLocationInWindow(location)
            val rect = Rect(
                location[0],
                location[1],
                location[0] + width,
                location[1] + height
            )

            val frameTask = object : Runnable {
                override fun run() {
                    if (frameIndex >= totalFrames) {
                        encoder.stop {
                            onFinish(outputFile)
                        }
                        return
                    }

                    PixelCopy.request(
                        activity.window,
                        rect,
                        bitmap,
                        { result ->
                            if (result == PixelCopy.SUCCESS) {
                                encoder.encodeFrame(bitmap)
                            }
                            frameIndex++
                            handler.postDelayed(this, (1000 / fps).toLong())
                        },
                        handler
                    )
                }
            }

            handler.post(frameTask)
        }
    }
}
