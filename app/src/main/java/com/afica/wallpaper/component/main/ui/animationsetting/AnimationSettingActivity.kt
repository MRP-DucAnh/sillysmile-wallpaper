package com.afica.wallpaper.component.main.ui.animationsetting

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.SurfaceTexture
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.Button
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.videopreview.VideoPreviewActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivityAnimationSettingBinding
import com.afica.wallpaper.utils.video.ViewToVideoRecorder
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class AnimationSettingActivity : BaseActivity<ActivityAnimationSettingBinding>() {

    private lateinit var player: ExoPlayer
    private lateinit var videoPath: String

    override fun provideViewBinding(): ActivityAnimationSettingBinding {
        return ActivityAnimationSettingBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        videoPath = copyAssetToCache(this, AppMemmory.currentVideoPath)

        setupPlayer()
        setupSeekBars()
        viewBinding.backgroundView.post {
            // Đặt vị trí ban đầu ở giữa backgroundView
            val backgroundHeight = viewBinding.backgroundView.height.toFloat()
            val textureHeight = viewBinding.textureView.height * viewBinding.textureView.scaleY
            viewBinding.textureView.y = (backgroundHeight - textureHeight) / 2
        }
        viewBinding.exportButton.setOnClickListener {
                startRecording()
        }

        setUpToolBarView()
    }

    private fun setupPlayer() {
        player = ExoPlayer.Builder(this).build().apply {
            val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))
            setMediaItem(mediaItem)
            repeatMode = Player.REPEAT_MODE_ALL
            volume = 0f  // Mute the sound for preview
            prepare()
        }

        viewBinding.textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                player.setVideoSurface(Surface(surface))
                player.playWhenReady = true
            }
            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                player.setVideoSurface(null)
                return true
            }
            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
        }
    }

    private fun setupSeekBars() {
        viewBinding.sizeSeekBar.apply {
            max = 200
            progress = 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val scale = progress / 100f
                    viewBinding.textureView.scaleX = scale
                    viewBinding.textureView.scaleY = scale
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        viewBinding.positionSeekBar.apply {
            max = 130 // Giới hạn từ 0-100%
            progress = 50 // Bắt đầu ở giữa (50%)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    // Tính toán phạm vi di chuyển cho textureView
                    val backgroundHeight = viewBinding.backgroundView.height.toFloat()
                    val textureHeight = viewBinding.textureView.height * viewBinding.textureView.scaleY

                    // Tính toán vị trí Y mới (từ 0% đến 100% của background)
                    val minY = textureHeight / 2 // Giới hạn dưới (không để textureView vượt quá đáy)
                    val maxY = backgroundHeight - textureHeight / 2 // Giới hạn trên
                    val range = maxY - minY

                    // Ánh xạ progress (0-100) vào phạm vi di chuyển
                    val newY = minY + (range * progress / 100f)

                    // Đặt vị trí Y cho textureView (tính từ top của backgroundView)
                    viewBinding.textureView.y = newY - textureHeight / 2
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
    }

    private fun copyAssetToCache(context: Context, assetPath: String): String {
        val inputStream = context.assets.open(assetPath)
        val outFile = File(context.cacheDir, "temp_input.mp4")
        inputStream.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        return outFile.absolutePath
    }



    private fun setUpToolBarView() {
        viewBinding.apply {
            toolBar.tvTitle.text = getString(R.string.animationsetting)
            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnLeft.visibility = View.VISIBLE
            toolBar.btnRightImg.setImageResource(R.drawable.preview_btn)
//            toolBar.tvTitle.setTextColor(resources.getColor(R.color.purple, theme))
//            toolBar.btnRight.setImageTintList(ColorStateList.valueOf(resources.getColor(R.color.white, theme)))
            toolBar.tvTitle.typeface = Typeface.createFromAsset(assets, "fonts/belanosima.ttf")
            toolBar.tvTitle.textSize = 20f
        }

        // Xử lý click vào nút Settings
        viewBinding.toolBar.btnRight.setOnClickListener {
            val intent = Intent(this, VideoPreviewActivity::class.java)
            intent.putExtra("VIDEO_PATH", videoPath)
            intent.putExtra("SIZE_PROGRESS", viewBinding.sizeSeekBar.progress)
            intent.putExtra("POSITION_PROGRESS", viewBinding.positionSeekBar.progress)
            startActivity(intent)
        }
    }

    private fun startRecording(){
        val retriever = android.media.MediaMetadataRetriever()
        retriever.setDataSource(videoPath)
        val durationStr = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
        val durationMs = durationStr?.toLongOrNull() ?: 5000L // fallback nếu có lỗi

        val frameRateStr = retriever.extractMetadata(
            android.media.MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE
        ) ?: retriever.extractMetadata(
            android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT
        )?.let { frameCount ->
            (frameCount.toFloat() / (durationMs / 1000f)).toInt().toString()
        }

        val fps = frameRateStr?.toFloatOrNull()?.toInt() ?: 30 // fallback nếu không có

        retriever.release()

        val recorder = ViewToVideoRecorder(
            activity = this,
            view = findViewById(R.id.screen), // includes the TextureView
            durationMs = durationMs,
            fps = fps
        )

        recorder.startRecording { file ->
            Toast.makeText(this, "Saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }
}
