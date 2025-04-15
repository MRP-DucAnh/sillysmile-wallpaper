package com.afica.wallpaper.component.main.ui.showlivewallpaper.preview



import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.database.AppMemmory
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@HiltViewModel
class LiveWallpaperPreviewViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : BaseViewModel() {

    private val _videoPath = MutableLiveData<String?>()
    val videoPath: LiveData<String?> get() = _videoPath

    private val _player = MutableLiveData<ExoPlayer?>()
    val player: LiveData<ExoPlayer?> get() = _player


    init {
        loadVideoPath()
    }

    private val _setWallpaperEvent = MutableSharedFlow<Int>()
    val setWallpaperEvent = _setWallpaperEvent.asSharedFlow()

    suspend fun setWallpaper(type: Int) {
        _setWallpaperEvent.emit(type)
    }


    private fun loadVideoPath() {
        _videoPath.value = AppMemmory.currentVideoPath
    }



    fun initializePlayer(application: Application) {
        _videoPath.value?.let { path ->
            try {
                val videoUri = Uri.parse(path)
                _player.value = ExoPlayer.Builder(application).build().apply {
                    setMediaItem(MediaItem.fromUri(videoUri))
                    repeatMode = ExoPlayer.REPEAT_MODE_ALL
                    volume = 0f  // Mute the sound for preview
                    prepare()
                    playWhenReady = true
                }
            } catch (e: Exception) {
                // Log error or handle it gracefully
                Log.e("LiveWallpaperPreviewVM", "Error initializing player: ${e.message}")
            }
        }
    }

    fun releasePlayer() {
        _player.value?.release()
        _player.value = null
    }


}
