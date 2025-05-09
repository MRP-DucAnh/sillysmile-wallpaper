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
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.videopreview.VideoPreviewActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivityAnimationSettingBinding
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.video.ViewToVideoRecorder
import com.afica.wallpaper.utils.wallpaperhelper.VideoLiveWallpaperService
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.audio.AudioAttributes
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.getValue

@AndroidEntryPoint
class AnimationSettingActivity : BaseActivity<ActivityAnimationSettingBinding>() {
    private val viewModel: AnimationSettingViewModel by viewModels()
    private var isExporting = false
    private val wallpaperLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                // Người dùng đã đặt hình nền thành công
                Toast.makeText(this, "Wallpaper set successfully!", Toast.LENGTH_SHORT).show()
            } else {
                // Người dùng không đặt hình nền hoặc có lỗi xảy ra
                Toast.makeText(this, "Failed to set wallpaper.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun provideViewBinding(): ActivityAnimationSettingBinding {
        return ActivityAnimationSettingBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun initViews() {
        super.initViews()
        BannerAdsUtils.initBannerAll(this, this, viewBinding.frAdsBanner)

//        videoPath = copyAssetToCache(this, AppMemmory.currentVideoPath)

//        setupPlayer()
        setupSeekBars()
        viewBinding.backgroundView.post {
            // Đặt vị trí ban đầu ở giữa backgroundView
            val backgroundHeight = viewBinding.backgroundView.height.toFloat()
            val textureHeight = viewBinding.textureView.height * viewBinding.textureView.scaleY
            viewBinding.textureView.y = (backgroundHeight - textureHeight) / 2
        }
        viewBinding.exportButton.setOnClickListener {
            viewModel.videoPath.value?.let { path ->
                if (!isExporting) {

                    hideViewWhenRecord(true)
                    startRecording(path)
                }
            }

            viewModel.updateUsedLiveWallpapers(listOf(AppMemmory.currentLiveWallpaper))
        }

        setUpToolBarView()


        viewBinding.includeLoading.cancelExportButton.setOnClickListener {
            isExporting = false
            hideViewWhenRecord(false)
            // Nếu bạn muốn cancel luôn tiến trình ghi thì cần cập nhật ViewToVideoRecorder để hỗ trợ cancel.
        }
    }

    override fun initObserver() {
        super.initObserver()
        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.videoPath.observe(this) { videoPath ->
            if (!videoPath.isNullOrEmpty() && viewModel.player.value == null) {
                viewModel.initializePlayer(application)

            }
        }


        viewModel.player.observe(this) { player ->
            if (player != null) {
                setupPlayer(player)
            }
        }

    }


    private fun setupPlayer(player: ExoPlayer) {


        val surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(
                surface: SurfaceTexture,
                width: Int,
                height: Int
            ) {
                setSurfaceToPlayer(player, surface)
                if (player.playbackState != Player.STATE_READY && player.playbackState != Player.STATE_BUFFERING) {
                    player.prepare()
                }
                player.playWhenReady = true
            }

            override fun onSurfaceTextureSizeChanged(
                surface: SurfaceTexture,
                width: Int,
                height: Int
            ) {
                setSurfaceToPlayer(player, surface)
            }

            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                player.playWhenReady = false // Pause the player first
                player.setVideoSurface(null)
                return true
            }

            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                // Optional: Handle UI updates if needed
            }
        }
        viewBinding.textureView.surfaceTextureListener = surfaceTextureListener

        // Initial check if surface is already available
        viewBinding.textureView.surfaceTexture?.let { surfaceTexture ->
            setSurfaceToPlayer(player, surfaceTexture)
            if (player.playbackState != Player.STATE_READY && player.playbackState != Player.STATE_BUFFERING) {
                player.prepare()
            }
            player.playWhenReady = true
        }
    }

    private fun setSurfaceToPlayer(player: ExoPlayer, surfaceTexture: SurfaceTexture) {
        val videoSurface = Surface(surfaceTexture)
        player.setVideoSurface(videoSurface)
    }


    private fun setupSeekBars() {
        viewBinding.sizeSeekBar.apply {
            max = 200
            progress = 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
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
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    // Tính toán phạm vi di chuyển cho textureView
                    val backgroundHeight = viewBinding.backgroundView.height.toFloat()
                    val textureHeight =
                        viewBinding.textureView.height * viewBinding.textureView.scaleY

                    // Tính toán vị trí Y mới (từ 0% đến 100% của background)
                    val minY =
                        textureHeight / 2 // Giới hạn dưới (không để textureView vượt quá đáy)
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
//            intent.putExtra("VIDEO_PATH", videoPath)
            intent.putExtra("SIZE_PROGRESS", viewBinding.sizeSeekBar.progress)
            intent.putExtra("POSITION_PROGRESS", viewBinding.positionSeekBar.progress)
            startActivity(intent)
        }

        viewBinding.toolBar.btnLeft.setSafeOnClickListener {
            finishAndRemoveTask()
        }
    }

    private fun startRecording(videoCachePath: String) {
        isExporting = true
        viewBinding.includeLoading.root.visibility = View.VISIBLE
        val retriever = android.media.MediaMetadataRetriever()
        retriever.setDataSource(videoCachePath)
        val durationStr =
            retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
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
            runOnUiThread {
                isExporting = false

                hideViewWhenRecord(false)
                if (file != null) {
//                    Toast.makeText(this, "Saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                    viewModel._exportedLiveWallpaperPath.value = file.absolutePath

                    // Ghi đường dẫn video vào file "URL" trước khi gọi Service
                    try {
                        openFileOutput("URL", Context.MODE_PRIVATE).use {
                            it.write(file.absolutePath.toByteArray())
                        }
                        VideoLiveWallpaperService.setToWallPaper(this, wallpaperLauncher)
                    } catch (e: IOException) {
                        Toast.makeText(
                            this,
                            "Failed to set wallpaper: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                        e.printStackTrace()
                    }
                } else {
                    Toast.makeText(this, "Failed to export video.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    override fun onStop() {
        super.onStop()
        viewModel.player.value?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.releasePlayer()
    }

    override fun onResume() {
        super.onResume()

        viewModel.player.value?.playWhenReady = true  // Tiếp tục phát khi quay lại
    }

    private fun hideViewWhenRecord(hide :Boolean= true ){
        if (hide){
            viewBinding.includeLoading.root.visibility = View.VISIBLE
            viewBinding.toolBar.root.visibility = View.GONE
            viewBinding.editView.visibility = View.GONE
        }else{
            viewBinding.includeLoading.root.visibility = View.GONE
            viewBinding.toolBar.root.visibility = View.VISIBLE
            viewBinding.editView.visibility = View.VISIBLE
        }
    }
}
