package com.afica.wallpaper.utils.video

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.view.TextureView
import android.view.View
import com.arthenica.ffmpegkit.FFmpegKit
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

class VideoRenderer(private val context: Context) {

    fun renderViewToVideo(
        backgroundView: View,
        textureView: TextureView,
        videoSourcePath: String,
        outputPath: String,
        durationMs: Long,
        callback: (Boolean) -> Unit
    ) {
        val videoWidth = 1080
        val videoHeight = 1920

        // Bước 1: Vẽ backgroundView thành bitmap
        val backgroundBitmap = Bitmap.createBitmap(backgroundView.width, backgroundView.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(backgroundBitmap)
        backgroundView.draw(canvas)

        // Bước 2: Scale lên đúng kích thước video (1080x1920)
        val scaledBitmap = Bitmap.createScaledBitmap(backgroundBitmap, videoWidth, videoHeight, true)

        // Bước 3: Lưu thành ảnh PNG
        val backgroundImageFile = File(context.cacheDir, "background.png")
        FileOutputStream(backgroundImageFile).use { out ->
            scaledBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        // Bước 4: Tính vị trí overlay của textureView trên canvas video
        val scaleX = textureView.scaleX
        val scaleY = textureView.scaleY

        val originalX = textureView.x
        val originalY = textureView.y + textureView.translationY

        val videoFrameX = (originalX / backgroundView.width.toFloat()) * videoWidth
        val videoFrameY = (originalY / backgroundView.height.toFloat()) * videoHeight

        val scaledWidth = textureView.width * scaleX * (videoWidth / backgroundView.width.toFloat())
        val scaledHeight = textureView.height * scaleY * (videoHeight / backgroundView.height.toFloat())

        val overlayX = videoFrameX.roundToInt()
        val overlayY = videoFrameY.roundToInt()
        val overlayW = scaledWidth.roundToInt()
        val overlayH = scaledHeight.roundToInt()

        // Bước 5: FFmpeg - overlay video lên ảnh
        val durationSec = durationMs / 1000.0

        val ffmpegCommand = listOf(
            "-y",
            "-i", backgroundImageFile.absolutePath,
            "-i", videoSourcePath,
            "-t", durationSec.toString(),
            "-filter_complex",
            "[1:v]scale=$overlayW:$overlayH[v];[0:v][v]overlay=$overlayX:$overlayY",
            "-c:v", "libx264",
            "-pix_fmt", "yuv420p",
            "-r", "30",
            outputPath
        ).joinToString(" ")

        FFmpegKit.executeAsync(ffmpegCommand) { session ->
            val returnCode = session.returnCode
            callback(returnCode.isValueSuccess)
        }
    }
}
