package com.afica.wallpaper.component.main.ui.fragment.viewwallpaper

import android.content.Context
import android.content.res.AssetManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.WallpaperModel
import javax.inject.Inject

class ViewWallpaperViewModel @Inject constructor(): BaseViewModel() {
    private val _wallpapers = MutableLiveData<List<WallpaperModel>>()
    val wallpapers: LiveData<List<WallpaperModel>> get() = _wallpapers

    fun loadImagesFromAssets(context: Context) {
        showLoading(true)

        val assetManager: AssetManager = context.assets
        val wallpaperList = mutableListOf<WallpaperModel>()

        try {
            val styleFolders = assetManager.list("wallpaper") ?: emptyArray()
            for (folder in styleFolders) {
                val imageFiles = assetManager.list("wallpaper/$folder") ?: continue
                for (fileName in imageFiles) {
                    if (fileName.endsWith(".webp", true)) {
                        val path = "file:///android_asset/wallpaper/$folder/$fileName"
                        val style = folder.replaceFirstChar { it.uppercaseChar() }
                        wallpaperList.add(
                            WallpaperModel(
                                path = path,
                                style = style
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        _wallpapers.postValue(wallpaperList)
        showLoading(false)
    }
}