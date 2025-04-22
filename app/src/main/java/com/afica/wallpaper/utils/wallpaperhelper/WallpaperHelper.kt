package com.afica.wallpaper.utils.wallpaperhelper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object WallpaperHelper {

    interface WallpaperCallback {
        fun onSuccess()
        fun onFailure(e: Exception?)
    }

    fun applyWallpaper(
        context: Context,
        bitmap: Bitmap,
        flags: Int,
        callback: WallpaperCallback? = null
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val wallpaperManager = WallpaperManager.getInstance(context)

                val displayMetrics = context.resources.displayMetrics
                val screenWidth = displayMetrics.widthPixels
                val screenHeight = displayMetrics.heightPixels

                val scaledBitmap = Bitmap.createScaledBitmap(bitmap, screenWidth, screenHeight, true)

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    wallpaperManager.setBitmap(scaledBitmap, null, true, flags)
                } else {
                    wallpaperManager.setBitmap(scaledBitmap)
                }

                withContext(Dispatchers.Main) {
                    callback?.onSuccess()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    callback?.onFailure(e)
                }
            }
        }
    }
}
