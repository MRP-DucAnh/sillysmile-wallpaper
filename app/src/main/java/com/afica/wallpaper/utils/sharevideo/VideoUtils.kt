package com.afica.wallpaper.utils.sharevideo

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object VideoUtils {

    fun shareVideo(context: Context, videoUri: Uri) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/*"
            putExtra(Intent.EXTRA_STREAM, videoUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share video via"))
    }

    fun shareAssetVideo(context: Context, assetFilePath: String) {
        val cacheFile = copyAssetToCache(context, assetFilePath) ?: run {
            Toast.makeText(context, "Failed to share video", Toast.LENGTH_SHORT).show()
            return
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", cacheFile)
        shareVideo(context, uri)
    }


    private fun copyAssetToCache(context: Context, assetFilePath: String): File? {
        return try {
            // Sử dụng tên cố định thay vì lấy từ asset path
            val outFile = File(context.cacheDir, "shared_video_temp.mp4")

            // Luôn ghi đè file cũ
            context.assets.open(assetFilePath).use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }

            outFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


}
