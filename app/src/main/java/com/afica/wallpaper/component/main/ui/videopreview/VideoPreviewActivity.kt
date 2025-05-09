package com.afica.wallpaper.component.main.ui.videopreview

import android.content.Context
import android.content.Intent
import android.graphics.SurfaceTexture
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivityVideoPreviewBinding
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.video.ViewToVideoRecorder
import com.google.android.exoplayer2.C

import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import java.io.File
import java.io.FileOutputStream

class VideoPreviewActivity : BaseActivity<ActivityVideoPreviewBinding>() {


    private lateinit var player: ExoPlayer
    private var videoPath: String = ""
    private var sizeProgress: Int = 100 // Mặc định 100
    private var positionProgress: Int = 100 // Mặc định 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        // Nhận dữ liệu từ Intent
//        videoPath = intent.getStringExtra("VIDEO_PATH") ?: ""
        videoPath = copyAssetToCache(this, AppMemmory.currentVideoPath)
        sizeProgress = intent.getIntExtra("SIZE_PROGRESS", 100)
        positionProgress = intent.getIntExtra("POSITION_PROGRESS", 100)

        setupPlayer()
    }

    override fun provideViewBinding(): ActivityVideoPreviewBinding {
        return ActivityVideoPreviewBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        super.initViews()
        BannerAdsUtils.initBannerAll(this, this, viewBinding.frAdsBanner)

        setUpToolBarView()
    }

    private fun setupPlayer() {
        val trackSelector = DefaultTrackSelector(this).apply {
            setParameters(buildUponParameters().setRendererDisabled(C.TRACK_TYPE_AUDIO, true))
        }

        player = ExoPlayer.Builder(this)
            .setTrackSelector(trackSelector)
            .build().apply {
                val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))
                setMediaItem(mediaItem)
                repeatMode = Player.REPEAT_MODE_ALL
                prepare()
            }

        viewBinding.textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                player.setVideoSurface(Surface(surface))
                player.playWhenReady = true

                viewBinding.backgroundView2.post {
                    adjustTextureView()
                }
            }

            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                player.setVideoSurface(null)
                return true
            }

            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
        }
    }


    private fun adjustTextureView() {
        // Tính toán scale từ sizeProgress (giống AnimationSettingActivity)
        val scale = sizeProgress / 100f
        viewBinding.textureView.scaleX = scale
        viewBinding.textureView.scaleY = scale

        // Tính toán vị trí từ positionProgress (giống AnimationSettingActivity)
        val backgroundHeight = viewBinding.backgroundView2.height.toFloat()
        val textureHeight = viewBinding.textureView.height * viewBinding.textureView.scaleY

        // Tính toán giống như trong AnimationSettingActivity
        val minY = textureHeight / 2
        val maxY = backgroundHeight - textureHeight / 2
        val range = maxY - minY
        val newY = minY + (range * positionProgress / 100f)


        viewBinding.textureView.y = newY - textureHeight / 2
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }

    private fun startRecording(){
        val recorder = ViewToVideoRecorder(
            activity = this,
            view = findViewById(R.id.backgroundView2), // includes the TextureView
            durationMs = 5000L,
            fps = 30
        )

        recorder.startRecording { file ->
            Toast.makeText(this, "Saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setUpToolBarView() {
        viewBinding.apply {
            toolBar.tvTitle.visibility = View.GONE
            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnLeft.visibility = View.VISIBLE
            toolBar.btnRightImg.setImageResource(R.drawable.export_btn)
            toolBar.btnRight.visibility = View.GONE
        }


        viewBinding.toolBar.btnLeft.setSafeOnClickListener {
            finish()
        }
        // Xử lý click vào nút Settings
        viewBinding.toolBar.btnRight.setOnClickListener {
            startRecording()
        }
    }

    private fun copyAssetToCache(context: Context, assetPath: String): String {
        val inputStream = context.assets.open(assetPath)
        val outFile = File(context.cacheDir, "temp_input2.mp4")
        inputStream.use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        return outFile.absolutePath
    }
}