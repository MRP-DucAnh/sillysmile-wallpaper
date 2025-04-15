package com.afica.wallpaper.utils.wallpaperhelper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.activity.result.ActivityResultLauncher
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSource
import java.io.IOException

class VideoLiveWallpaperService : WallpaperService() {

    internal inner class VideoEngine : Engine() {
        private var exoPlayer: ExoPlayer? = null
        private var videoUri: Uri? = null

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            // Đọc đường dẫn video từ file hoặc SharedPreferences
            videoUri = Uri.parse(
                this@VideoLiveWallpaperService.openFileInput("URL")
                    .bufferedReader().readText()
            )
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            initializeExoPlayer(holder)
        }

        private fun initializeExoPlayer(holder: SurfaceHolder) {
            // Initialize ExoPlayer
            exoPlayer = ExoPlayer.Builder(this@VideoLiveWallpaperService).build().apply {
                // Set the surface for video rendering
                setVideoSurfaceHolder(holder)

                // Create MediaSource from videoUri
                val dataSourceFactory = DefaultDataSource.Factory(this@VideoLiveWallpaperService)
                val mediaSource: MediaSource = ProgressiveMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(videoUri!!))

                // Prepare and play the video
                setMediaSource(mediaSource)
                prepare()
                playWhenReady = true
                repeatMode = Player.REPEAT_MODE_ALL // Loop the video
                volume = 0f
                playWhenReady = true  // Tự động phát video
                }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            if (visible) {
                exoPlayer?.play() // Tiếp tục phát video
            } else {
                exoPlayer?.pause() // Tạm dừng video
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            releaseExoPlayer() // Giải phóng ExoPlayer
        }

        override fun onDestroy() {
            super.onDestroy()
            releaseExoPlayer() // Giải phóng ExoPlayer
        }

        private fun releaseExoPlayer() {
            exoPlayer?.release()
            exoPlayer = null
        }
    }

    override fun onCreateEngine(): Engine {
        return VideoEngine()
    }

    companion object {
        fun setToWallPaper(context: Context, wallpaperLauncher: ActivityResultLauncher<Intent>) {
            val intentSet = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(context, VideoLiveWallpaperService::class.java)
                )
            }
            wallpaperLauncher.launch(intentSet)

            try {
                WallpaperManager.getInstance(context).clear()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }
}