package com.afica.wallpaper.component.main.ui.videopreview

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import javax.inject.Inject

class VideoPreviewViewModel @Inject constructor() : ViewModel() {
    private val _player = MutableLiveData<ExoPlayer?>()
    val player: LiveData<ExoPlayer?> get() = _player

    private val _videoPath = MutableLiveData<String>()
    val videoPath: LiveData<String> get() = _videoPath

    private val _sizeProgress = MutableLiveData<Int>(100)
    val sizeProgress: LiveData<Int> get() = _sizeProgress

    private val _positionProgress = MutableLiveData<Int>(50)
    val positionProgress: LiveData<Int> get() = _positionProgress

    fun initialize(context: Context, videoPath: String, sizeProgress: Int, positionProgress: Int) {
        _videoPath.value = videoPath
        _sizeProgress.value = sizeProgress
        _positionProgress.value = positionProgress

        initializePlayer(context)
    }

    private fun initializePlayer(context: Context) {
        val player = ExoPlayer.Builder(context).build().apply {
            _videoPath.value?.let { path ->
                val mediaItem = MediaItem.fromUri(Uri.parse(path))
                setMediaItem(mediaItem)
                repeatMode = Player.REPEAT_MODE_ALL
                prepare()
            }
        }
        _player.value = player
    }

    override fun onCleared() {
        super.onCleared()
        _player.value?.release()
    }
}