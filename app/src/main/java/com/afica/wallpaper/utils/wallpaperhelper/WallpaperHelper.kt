package com.afica.wallpaper.utils.wallpaperhelper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object WallpaperHelper {

    fun applyWallpaper(context: Context, bitmap: Bitmap, flags: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val wallpaperManager = WallpaperManager.getInstance(context)

                // Lấy kích thước màn hình
                val displayMetrics = context.resources.displayMetrics
                val screenWidth = displayMetrics.widthPixels
                val screenHeight = displayMetrics.heightPixels

                // Resize bitmap theo kích thước màn hình
                val scaledBitmap = Bitmap.createScaledBitmap(bitmap, screenWidth, screenHeight, true)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    // API 24+ (Nougat trở lên)
                    wallpaperManager.setBitmap(scaledBitmap, null, true, flags)
                } else {
                    // API 23 trở xuống chỉ hỗ trợ set cho màn hình chính
                    wallpaperManager.setBitmap(scaledBitmap)
                }

                // Hiển thị thông báo trên UI thread
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Wallpaper applied successfully!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to apply wallpaper", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}