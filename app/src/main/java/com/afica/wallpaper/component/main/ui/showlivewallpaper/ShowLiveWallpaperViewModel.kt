package com.afica.wallpaper.component.main.ui.showlivewallpaper

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.database.AppMemmory
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class ShowLiveWallpaperViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : BaseViewModel() {

    private val _videoPath = MutableLiveData<String?>()
    val videoPath: LiveData<String?> get() = _videoPath

    private val _player = MutableLiveData<ExoPlayer?>()
    val player: LiveData<ExoPlayer?> get() = _player

    private val _shareIntent = MutableLiveData<Intent?>()
    val shareIntent: LiveData<Intent?> get() = _shareIntent

    init {
        loadVideoPath()
    }

    private fun loadVideoPath() {
        _videoPath.value = AppMemmory.currentVideoPath
    }

    fun reloadVideoPath(){
        _videoPath.value = AppMemmory.currentVideoPath
    }

    fun initializePlayer(application: Application) {
        _videoPath.value?.let { path ->
            val videoUri = Uri.parse(path)
            _player.value = ExoPlayer.Builder(application).build().apply {
                setMediaItem(MediaItem.fromUri(videoUri))
                repeatMode = ExoPlayer.REPEAT_MODE_ALL
                volume = 0f
                prepare()
                playWhenReady = true
            }
        }
    }

    fun releasePlayer() {
        _player.value?.release()
        _player.value = null
    }

    fun createShareIntent() {
        _videoPath.value?.let { path ->
            val videoUri = Uri.parse(path)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "video/*"
                putExtra(Intent.EXTRA_STREAM, videoUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            _shareIntent.value = Intent.createChooser(intent, "Share video via")
        }
    }

    fun clearShareIntent() {
        _shareIntent.postValue(null) // Đặt lại giá trị để không bị gọi lại
    }
}
