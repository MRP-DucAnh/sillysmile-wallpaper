package com.afica.wallpaper.component.main.ui.videopreview

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.afica.wallpaper.databinding.ActivityVideoPreviewBinding
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import java.io.File

class VideoPreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVideoPreviewBinding
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Lấy video path từ 2 nguồn:
        // 1. Từ intent (khi preview trước khi lưu)
        // 2. Từ file lưu trong bộ nhớ trong (khi mở lại sau khi lưu)
        val videoPath = intent.getStringExtra("VIDEO_PATH") ?: getSavedVideoPath()

        if (videoPath != null && File(videoPath).exists()) {
            initializePlayer(videoPath)
        } else {
            Toast.makeText(this, "Không tìm thấy video hoặc file video bị hỏng", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun getSavedVideoPath(): String? {
        return try {
            val path = openFileInput("URL").bufferedReader().use { it.readText() }
            if (File(path).exists()) path else null
        } catch (e: Exception) {
            null
        }
    }

    private fun initializePlayer(videoPath: String) {
        try {
            player = ExoPlayer.Builder(this).build().apply {
                val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))
                setMediaItem(mediaItem)
                repeatMode = Player.REPEAT_MODE_ALL
                playWhenReady = true
                addListener(object : Player.Listener {
                    override fun onPlayerError(error: com.google.android.exoplayer2.PlaybackException) {
                        super.onPlayerError(error)
                        runOnUiThread {
                            Toast.makeText(
                                this@VideoPreviewActivity,
                                "Lỗi phát video: ${error.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        finish()
                    }

                    override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
                        if (playbackState == Player.STATE_IDLE || playbackState == Player.STATE_ENDED) {
                            runOnUiThread {
                                Toast.makeText(
                                    this@VideoPreviewActivity,
                                    "Không thể phát video",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                })
                prepare()
            }
            binding.videoView.player = player
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi khởi tạo trình phát video: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        player?.pause()
    }

    override fun onResume() {
        super.onResume()
        player?.play()
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
}