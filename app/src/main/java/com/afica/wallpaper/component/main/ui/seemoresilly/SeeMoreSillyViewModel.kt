package com.afica.wallpaper.component.main.ui.seemoresilly

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SeeMoreSillyViewModel  @Inject constructor(): BaseViewModel() {

    private val _sillySmiles = MutableLiveData<List<LiveWallpaperModel>>()
    val sillySmiles: LiveData<List<LiveWallpaperModel>> get() = _sillySmiles


    fun loadSillySmilesFromAssets(context: Context) {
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
                            path = videoPath,
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        _sillySmiles.postValue(videoList)
        showLoading(false)
    }
}