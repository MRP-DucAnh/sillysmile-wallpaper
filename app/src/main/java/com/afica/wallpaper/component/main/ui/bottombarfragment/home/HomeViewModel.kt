package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Context
import android.content.res.AssetManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import com.afica.wallpaper.domain.usecase.loadall.LoadAllWallpaperUseCase
import com.afica.wallpaper.domain.usecase.loaddatahome.LoadHomeDoubleUseCase
import com.afica.wallpaper.domain.usecase.loaddatahome.LoadHomeDoubleUseCase.Params
import com.afica.wallpaper.domain.usecase.togglelike.ToggleLikeWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel  @Inject constructor(
    private val loadDoubleData: LoadHomeDoubleUseCase,
    private val loadData: LoadAllWallpaperUseCase,
    private val toggleLikeUseCase: ToggleLikeWallpaperUseCase
): BaseViewModel() {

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

    fun loadImagesFromAssets(context: Context, maxImages: Int) {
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
                                id = fileName,
                                path = path,
                                style = style
                            )
                        )
                    }
                }
            }

            // Random lấy số lượng ảnh tối đa
            val randomWallpapers = wallpaperList.shuffled().take(maxImages)

            _wallpapers.postValue(randomWallpapers)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



//    fun loadDoubleWallpaperFromAssets(context: Context, numberOfItems: Int, isRandom: Boolean) {
//        showLoading(true)
//        val assetManager = context.assets
//        val wallpaperList = mutableListOf<DoubleWallpaperModel>()
//
//        try {
//            val lsFiles = mutableListOf<String>()
//            val hsFiles = mutableListOf<String>()
//
//            // Lấy tất cả file trong thư mục doublewallpaper
//            val allFiles = assetManager.list("doublewallpaper") ?: emptyArray()
//
//            // Phân loại file ls và hs
//            for (file in allFiles) {
//                if (file.startsWith("ls")) {
//                    lsFiles.add(file)
//                } else if (file.startsWith("hs")) {
//                    hsFiles.add(file)
//                }
//            }
//
//            // Sắp xếp đúng theo số thứ tự để khớp cặp
//            lsFiles.sortBy { getNumberFromFileName(it) }
//            hsFiles.sortBy { getNumberFromFileName(it) }
//
//            // Kết hợp thành các cặp DoubleWallpaperModel
//            val allPairs = mutableListOf<DoubleWallpaperModel>()
//            val pairCount = minOf(lsFiles.size, hsFiles.size)
//            for (i in 0 until pairCount) {
//                val lockPath = "file:///android_asset/doublewallpaper/${lsFiles[i]}"
//                val homePath = "file:///android_asset/doublewallpaper/${hsFiles[i]}"
//                allPairs.add(DoubleWallpaperModel(id = lsFiles[i]+hsFiles[i],lockScreenPath = lockPath, homeScreenPath = homePath))
//            }
//
//            // Nếu isRandom, shuffle trước rồi mới lấy numberOfItems
//            val finalList = if (isRandom) {
//                allPairs.shuffled().take(numberOfItems)
//            } else {
//                allPairs.take(numberOfItems)
//            }
//
//            wallpaperList.addAll(finalList)
//
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//
//        _doubleWallpapers.postValue(wallpaperList)
//        showLoading(false)
//    }

//    // Hàm phụ để lấy số từ tên file "ls (1).jpg"
//    private fun getNumberFromFileName(fileName: String): Int {
//        val regex = "\\((\\d+)\\)".toRegex()
//        val match = regex.find(fileName)
//        return match?.groupValues?.get(1)?.toIntOrNull() ?: 0
//    }

    fun loadDoubleWallpaperFromAssets(context: Context, numberOfItems: Int, isRandom: Boolean) {
        viewModelScope.launch {
            loadDoubleData.execute(Params(context, numberOfItems, isRandom)).collect { wallpapers ->
                _doubleWallpapers.value = wallpapers
            }
        }
    }


    fun loadSillySmilesFromAssets(context: Context, numberOfItems: Int, isRandom: Boolean) {
        showLoading(true)

        val assetManager = context.assets
        val videoList = mutableListOf<LiveWallpaperModel>()

        try {
            val videoFiles = assetManager.list("video") ?: emptyArray()
            for (fileName in videoFiles) {
                if (fileName.endsWith(".mp4", ignoreCase = true)) {
                    val videoPath = "video/$fileName"
                    videoList.add(
                        LiveWallpaperModel(
                            id = fileName,
                            path = videoPath,
                            // thumbnailPath = "file:///android_asset/thumbnails/${fileName.replace(".mp4", ".jpg")}"
                        )
                    )
                }
            }

            // Xử lý random và số lượng items
            val finalList = if (isRandom) {
                videoList.shuffled().take(numberOfItems)
            } else {
                videoList.take(numberOfItems)
            }

            _sillySmiles.postValue(finalList)
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            showLoading(false)
        }
    }

    fun toggleLike(model: WallpaperModel) {
        viewModelScope.launch {
            toggleLikeUseCase.execute(model)
        }
    }

    fun loadDataFromAssets(context: Context) {
        viewModelScope.launch {
            loadData.execute(LoadAllWallpaperUseCase.Params(context)).collect { wallpapers ->
                _wallpapers.value = wallpapers
            }
        }
    }

}