package com.afica.wallpaper.utils.video

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.util.Log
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

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var encoder: SurfaceVideoEncoder
    private var isRecording = false

    fun startRecording(onFinish: (File) -> Unit) {
        view.post {
            try {
                val width = view.width
                val height = view.height

                if (width <= 0 || height <= 0) {
                    throw IllegalStateException("View has invalid dimensions: $width x $height")
                }

                encoder = SurfaceVideoEncoder(width, height, fps, outputFile)
                encoder.start()

                isRecording = true
                val totalFrames = (durationMs * fps / 1000).toInt()
                var frameCount = 0

                val location = IntArray(2)
                view.getLocationInWindow(location)
                val rect = Rect(
                    location[0],
                    location[1],
                    location[0] + width,
                    location[1] + height
                )

                val frameIntervalMs = 1000L / fps

                val frameTask = object : Runnable {
                    override fun run() {
                        if (!isRecording || frameCount >= totalFrames) {
                            isRecording = false
                            encoder.stop { onFinish(outputFile) }
                            return
                        }

                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        try {
                            PixelCopy.request(
                                activity.window,
                                rect,
                                bitmap,
                                { result ->
                                    try {
                                        if (result == PixelCopy.SUCCESS) {
                                            encoder.encodeFrame(bitmap)
                                            frameCount++
                                        } else {
                                            Log.e("ViewToVideoRecorder", "PixelCopy failed: $result")
                                        }
                                    } finally {
                                        bitmap.recycle()
                                        if (isRecording) {
                                            handler.postDelayed(this, frameIntervalMs)
                                        }
                                    }
                                },
                                handler
                            )
                        } catch (e: Exception) {
                            bitmap.recycle()
                            Log.e("ViewToVideoRecorder", "Error capturing frame: ${e.message}")
                            if (isRecording) {
                                handler.postDelayed(this, frameIntervalMs)
                            }
                        }
                    }
                }

                handler.post(frameTask)
            } catch (e: Exception) {
                Log.e("ViewToVideoRecorder", "Failed to start recording: ${e.message}")
                onFinish(outputFile)
            }
        }
    }

    fun stopRecording() {
        isRecording = false
    }
}