package com.afica.wallpaper.component.main.ui.fragment.seemore4k

import android.content.Context
import android.content.res.AssetManager
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.domain.usecase.loadall.LoadAllDoubleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@HiltViewModel
class SeeMoreWallpaperViewModel @Inject constructor(
    private val loadAllDoubleUseCase: LoadAllDoubleUseCase
): BaseViewModel() {

    private val _wallpapers = MutableLiveData<List<WallpaperModel>>()
    val wallpapers: LiveData<List<WallpaperModel>> get() = _wallpapers

    private val _filteredWallpapers = MutableLiveData<List<WallpaperModel>>()  // danh sách đã lọc
    val filteredWallpapers: LiveData<List<WallpaperModel>> get() = _filteredWallpapers

    private val _setWallpaperEvent = MutableSharedFlow<Int>()
    val setWallpaperEvent = _setWallpaperEvent.asSharedFlow()

    private val _availableStyles = MutableLiveData<List<String>>()
    val availableStyles: LiveData<List<String>> get() = _availableStyles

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
        val stylesSet = mutableSetOf<String>()

        try {
            val styleFolders = assetManager.list("wallpaper") ?: emptyArray()
            for (folder in styleFolders) {
                val imageFiles = assetManager.list("wallpaper/$folder") ?: continue
                val styleName = folder.replaceFirstChar { it.uppercaseChar() }
                stylesSet.add(styleName)

                for (fileName in imageFiles) {
//                    if (fileName.endsWith(".webp", true)) {
                        val path = "file:///android_asset/wallpaper/$folder/$fileName"
                        wallpaperList.add(
                            WallpaperModel(
                                id = fileName,
                                path = path,
                                style = styleName
                            )
                        )
//                    }
                }
            }

            _availableStyles.postValue(stylesSet.toList().sortedBy { it.lowercase() })
            _wallpapers.postValue(wallpaperList)
            _filteredWallpapers.postValue(wallpaperList) // Initialize with all wallpapers
        } catch (e: Exception) {
            e.printStackTrace()
            _availableStyles.postValue(emptyList())
        }

        showLoading(false)
    }


    fun filterWallpapersByStyle(style: String?) {
        val currentList = _wallpapers.value ?: return
        val filteredList = if (style.isNullOrBlank()) {
            currentList
        } else {
            currentList.filter { it.style.equals(style, ignoreCase = true) }
        }
        _filteredWallpapers.postValue(filteredList)
    }


}