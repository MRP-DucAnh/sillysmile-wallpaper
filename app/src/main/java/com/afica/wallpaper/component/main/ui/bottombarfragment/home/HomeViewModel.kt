package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Context
import android.content.res.AssetManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel  @Inject constructor(): BaseViewModel() {

    private val _wallpapers = MutableLiveData<List<WallpaperModel>>()
    val wallpapers: LiveData<List<WallpaperModel>> get() = _wallpapers

    private val _sillySmiles = MutableLiveData<List<LiveWallpaperModel>>()
    val sillySmiles: LiveData<List<LiveWallpaperModel>> get() = _sillySmiles

    private val _doubleWallpapers = MutableLiveData<List<DoubleWallpaperModel>>()
    val doubleWallpapers: LiveData<List<DoubleWallpaperModel>> get() = _doubleWallpapers


    private val _setWallpaperEvent = MutableSharedFlow<Int>()
    val setWallpaperEvent = _setWallpaperEvent.asSharedFlow()

    suspend fun setWallpaper(type: Int) {
        _setWallpaperEvent.emit(type)
    }

    companion object {
        const val HOME_SCREEN = 1
        const val LOCK_SCREEN = 2
        const val BOTH = 3
    }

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