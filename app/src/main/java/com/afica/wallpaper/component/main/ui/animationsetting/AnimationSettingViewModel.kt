package com.afica.wallpaper.component.main.ui.animationsetting

import android.app.Application
import android.content.Context
import android.net.Uri
import android.view.View
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.domain.usecase.update.UpdateLiveWallpaperUseCase
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class AnimationSettingViewModel @Inject constructor(@ApplicationContext private val context: Context,
                                                    val updateData: UpdateLiveWallpaperUseCase,

                                                    ) :
    BaseViewModel() {
    private val _player = MutableLiveData<ExoPlayer?>()
    val player: LiveData<ExoPlayer?> get() = _player

    // Video path
    val _videoPath = MutableLiveData<String>()
    val videoPath: LiveData<String> get() = _videoPath

    val _exportedLiveWallpaperPath = MutableLiveData<String>()
    val exportedLiveWallpaperPath: LiveData<String> get() = _exportedLiveWallpaperPath

    init {
        loadVideoPath(context, AppMemmory.currentVideoPath)
    }


    fun loadVideoPath(context: Context, assetPath: String) {
        viewModelScope.launch {
            val path = copyAssetToCache(context, assetPath)
            _videoPath.postValue(path)
        }
    }

    fun initializePlayer(application: Application) {
        _videoPath.value?.let { path ->
            val videoUri = Uri.parse(path)

            val trackSelector = DefaultTrackSelector(application).apply {
                setParameters(buildUponParameters().setRendererDisabled(C.TRACK_TYPE_AUDIO, true))
            }

            _player.value = ExoPlayer.Builder(application)
                .setTrackSelector(trackSelector)
                .build().apply {
                    setMediaItem(MediaItem.fromUri(videoUri))
                    repeatMode = ExoPlayer.REPEAT_MODE_ALL
                    prepare()
                    playWhenReady = true
                }
        }
    }


    fun releasePlayer() {
        _player.value?.release()
        _player.value = null
    }


    private suspend fun copyAssetToCache(context: Context, assetPath: String): String {
        return withContext(Dispatchers.IO) {
            val inputStream = context.assets.open(assetPath)
            val outFile = File(context.cacheDir, "temp_input.mp4")
            inputStream.use { input ->
                FileOutputStream(outFile).use { output -> input.copyTo(output) }
            }
            outFile.absolutePath
        }
    }

    override fun onCleared() {
        super.onCleared()

    }

    fun updateUsedLiveWallpapers(usedItems: List<LiveWallpaperModel>) {
        usedItems.forEach { item ->
            item.isUsed = true
        }

        viewModelScope.launch {
            usedItems.forEach { item ->
                updateData.execute(item)
            }

        }

    }
}