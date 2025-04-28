package com.afica.wallpaper.component.main.ui.seemoredouble

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SeeMoreDoubleViewModel @Inject constructor() : BaseViewModel() {

    private val _doubleWallpapers = MutableLiveData<List<DoubleWallpaperModel>>()
    val doubleWallpapers: LiveData<List<DoubleWallpaperModel>> get() = _doubleWallpapers

    fun loadDoubleWallpaperFromAssets(context: Context) {
        showLoading(true)
        val assetManager = context.assets
        val wallpaperList = mutableListOf<DoubleWallpaperModel>()

        try {
            val lsFiles = mutableListOf<String>()
            val hsFiles = mutableListOf<String>()

            // Lấy tất cả file trong thư mục doublewallpaper
            val allFiles = assetManager.list("doublewallpaper") ?: emptyArray()

            // Phân loại file ls và hs
            for (file in allFiles) {
                if (file.startsWith("ls")) {
                    lsFiles.add(file)
                } else if (file.startsWith("hs")) {
                    hsFiles.add(file)
                }
            }

            // Sắp xếp đúng theo số thứ tự để khớp cặp
            lsFiles.sortBy { getNumberFromFileName(it) }
            hsFiles.sortBy { getNumberFromFileName(it) }

            // Kết hợp thành các cặp DoubleWallpaperModel
            val pairCount = minOf(lsFiles.size, hsFiles.size)
            for (i in 0 until pairCount) {
                val lockPath = "file:///android_asset/doublewallpaper/${lsFiles[i]}"
                val homePath = "file:///android_asset/doublewallpaper/${hsFiles[i]}"
                wallpaperList.add(DoubleWallpaperModel(lockScreenPath = lockPath, homeScreenPath = homePath))
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        _doubleWallpapers.postValue(wallpaperList)
        showLoading(false)
    }

    // Hàm phụ để lấy số từ tên file "ls (1).jpg"
    private fun getNumberFromFileName(fileName: String): Int {
        val regex = "\\((\\d+)\\)".toRegex()
        val match = regex.find(fileName)
        return match?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }
}