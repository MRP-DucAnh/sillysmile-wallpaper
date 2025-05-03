package com.afica.wallpaper.component.main.ui.showlivewallpaper

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.domain.usecase.loadall.LoadAllDoubleUseCase
import com.afica.wallpaper.domain.usecase.loadall.LoadAllSillySmileUseCase
import com.afica.wallpaper.domain.usecase.togglelike.ToggleLikeDoubleWallpaperUseCase
import com.afica.wallpaper.domain.usecase.togglelike.ToggleLikeLiveWallpaperUseCase
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShowLiveWallpaperViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val toggleLikeUseCase: ToggleLikeLiveWallpaperUseCase,
    private val loadData: LoadAllSillySmileUseCase

) : BaseViewModel() {

    private val _videoPath = MutableLiveData<String?>()
    val videoPath: LiveData<String?> get() = _videoPath

    private val _player = MutableLiveData<ExoPlayer?>()
    val player: LiveData<ExoPlayer?> get() = _player

    private val _shareIntent = MutableLiveData<Intent?>()
    val shareIntent: LiveData<Intent?> get() = _shareIntent

    private val _sillySmiles = MutableLiveData<List<LiveWallpaperModel>>()
    val sillySmiles: LiveData<List<LiveWallpaperModel>> get() = _sillySmiles

    init {
        loadVideoPath()
        loadSillySmilesFromAssets(context)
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

    fun loadSillySmilesFromAssets(context: Context) {
        viewModelScope.launch {
            loadData.execute(LoadAllSillySmileUseCase.Params(context)).collect { wallpapers ->
                _sillySmiles.value = wallpapers
            }
        }
    }

    fun toggleLike(model: LiveWallpaperModel) {
        viewModelScope.launch {
            toggleLikeUseCase.execute(model)
        }
    }
}
