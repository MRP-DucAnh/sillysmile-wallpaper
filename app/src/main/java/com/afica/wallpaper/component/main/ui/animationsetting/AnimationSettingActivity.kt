package com.afica.wallpaper.component.main.ui.animationsetting

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.SurfaceTexture
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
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
import com.afica.wallpaper.component.main.ui.videopreview.VideoPreviewActivity
import com.afica.wallpaper.utils.video.ColorRenderer
import com.afica.wallpaper.utils.video.EglManager
import com.afica.wallpaper.utils.video.VideoRenderer
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.CountDownLatch

class AnimationSettingActivity : AppCompatActivity() {

    private lateinit var player: ExoPlayer
    private lateinit var textureView: TextureView
    private lateinit var sizeSeekBar: SeekBar
    private lateinit var positionSeekBar: SeekBar
    private lateinit var exportButton: Button

    private lateinit var videoPath: String
    private lateinit var outputPath: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_animation_setting)

        textureView = findViewById(R.id.textureView)
        sizeSeekBar = findViewById(R.id.sizeSeekBar)
        positionSeekBar = findViewById(R.id.positionSeekBar)
        exportButton = findViewById(R.id.exportButton)

        // Copy từ assets vào cache
        videoPath = copyAssetToCache(this, "video/2.mp4")
        outputPath = File(getExternalFilesDir(null), "output.mp4").absolutePath

        setupPlayer()
        setupSeekBars()

        exportButton.setOnClickListener {
            exportAdjustedVideo()
        }

        findViewById<Button>(R.id.previewButton).setOnClickListener {
            val intent = Intent(this, VideoPreviewActivity::class.java)
            intent.putExtra("VIDEO_PATH", outputPath)
            startActivity(intent)
        }

    }

    private fun setupPlayer() {
        player = ExoPlayer.Builder(this).build()
        val mediaItem = MediaItem.fromUri(Uri.parse(videoPath))
        player.setMediaItem(mediaItem)
        player.repeatMode = Player.REPEAT_MODE_ALL
        player.prepare()

        textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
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
        sizeSeekBar.max = 200
        sizeSeekBar.progress = 100

        positionSeekBar.max = 200
        positionSeekBar.progress = 100

        sizeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val scale = progress / 100f
                textureView.scaleX = scale
                textureView.scaleY = scale
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        positionSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val translateY = (progress - 100) * 3f
                textureView.translationY = translateY
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun copyAssetToCache(context: Context, assetPath: String): String {
        val inputStream = context.assets.open(assetPath)
        val outFile = File(context.cacheDir, "temp_input.mp4")
        val outputStream = FileOutputStream(outFile)

        inputStream.copyTo(outputStream)
        inputStream.close()
        outputStream.close()

        return outFile.absolutePath
    }

    private fun exportAdjustedVideo() {
        // Show loading indicator
        exportButton.isEnabled = false
        exportButton.text = "Exporting..."

        // Run in background thread
        Thread {
            try {
                // 1. Get video information (can be done on background thread)
                val mediaMetadataRetriever = MediaMetadataRetriever()
                mediaMetadataRetriever.setDataSource(videoPath)
                val width = mediaMetadataRetriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toInt() ?: 1080
                val height = mediaMetadataRetriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toInt() ?: 1920
                val rotation = mediaMetadataRetriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toInt() ?: 0
                val frameRate = mediaMetadataRetriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_CAPTURE_FRAMERATE)?.toFloat() ?: 30f
                val duration = mediaMetadataRetriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0L
                mediaMetadataRetriever.release()

                // 2. Create MediaCodec encoder (can be done on background thread)
                val mimeType = "video/avc"
                val format = MediaFormat.createVideoFormat(mimeType, width, height).apply {
                    setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                    setInteger(MediaFormat.KEY_BIT_RATE, 5_000_000) // 5 Mbps
                    setInteger(MediaFormat.KEY_FRAME_RATE, frameRate.toInt())
                    setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
                }

                val encoder = MediaCodec.createEncoderByType(mimeType)
                encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                val inputSurface = encoder.createInputSurface()
                encoder.start()

                // 3. Prepare output file
                val outputFile = File(outputPath)
                if (outputFile.exists()) outputFile.delete()
                val outputStream = FileOutputStream(outputFile)
                val bufferInfo = MediaCodec.BufferInfo()

                // 4. Set up EGL context
                val eglManager = EglManager(width, height, inputSurface)
                eglManager.makeCurrent()

                // 5. Create renderers
                val videoRenderer = VideoRenderer(this, width, height)
                val backgroundRenderer = ColorRenderer(width, height, Color.RED)

                // 6. Get initial player state on main thread
                var originalPosition = 0L
                var videoWidth = 0
                var videoHeight = 0
                runOnUiThread {
                    player.pause()
                    player.seekTo(0)
                    originalPosition = player.currentPosition
                    videoWidth = player.videoSize.width
                    videoHeight = player.videoSize.height
                }

                // Wait for first frame
                Thread.sleep(100)

                // 7. Process frames
                val frameIntervalUs = (1_000_000 / frameRate).toLong()
                var presentationTimeUs = 0L

                while (presentationTimeUs < duration * 1000) {
                    // Seek player to current position on main thread
                    runOnUiThread {
                        player.seekTo(presentationTimeUs / 1000)
                    }

                    // Small delay to let player load the frame
                    Thread.sleep(10)

                    // Render frame
                    eglManager.prepareFrame()

                    // Draw background first
                    backgroundRenderer.draw()

                    // Then draw video with current transformations
                    val scale = runOnUiThreadAndWait { sizeSeekBar.progress / 100f }
                    val translateY = runOnUiThreadAndWait { (positionSeekBar.progress - 100) * 3f }

                    videoRenderer.setTransformations(scale, translateY)
                    videoRenderer.draw(videoWidth, videoHeight)

                    eglManager.swapBuffers(presentationTimeUs)

                    // Get encoded data
                    var encoderOutputAvailable = true
                    while (encoderOutputAvailable) {
                        val encoderStatus = encoder.dequeueOutputBuffer(bufferInfo, 10_000)
                        when (encoderStatus) {
                            MediaCodec.INFO_TRY_AGAIN_LATER -> {
                                encoderOutputAvailable = false
                            }
                            MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                                // Handle format change if needed
                            }
                            else -> {
                                if (encoderStatus >= 0) {
                                    val encodedData = encoder.getOutputBuffer(encoderStatus)
                                    encodedData?.let {
                                        if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0) {
                                            // Write to file
                                            it.position(bufferInfo.offset)
                                            it.limit(bufferInfo.offset + bufferInfo.size)
                                            outputStream.channel.write(it)
                                        }
                                        encoder.releaseOutputBuffer(encoderStatus, false)
                                    }
                                }
                            }
                        }
                    }

                    presentationTimeUs += frameIntervalUs
                }

                // 8. Clean up
                encoder.signalEndOfInputStream()
                while (true) {
                    val encoderStatus = encoder.dequeueOutputBuffer(bufferInfo, 10_000)
                    if (encoderStatus == MediaCodec.INFO_TRY_AGAIN_LATER) break

                    if (encoderStatus >= 0) {
                        val encodedData = encoder.getOutputBuffer(encoderStatus)
                        encodedData?.let {
                            if (bufferInfo.size > 0) {
                                it.position(bufferInfo.offset)
                                it.limit(bufferInfo.offset + bufferInfo.size)
                                outputStream.channel.write(it)
                            }
                            encoder.releaseOutputBuffer(encoderStatus, false)
                        }
                    }
                }

                outputStream.close()
                encoder.stop()
                encoder.release()
                eglManager.release()
                videoRenderer.release()
                backgroundRenderer.release()

                // Restore player state on UI thread
                runOnUiThread {
                    player.seekTo(originalPosition)
                    player.playWhenReady = true
                }

                // Save to internal storage
                saveVideoToInternalStorage(outputPath)

                runOnUiThread {
                    exportButton.isEnabled = true
                    exportButton.text = "Export Video"
                    Toast.makeText(this, "Video exported successfully", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    exportButton.isEnabled = true
                    exportButton.text = "Export Video"
                    Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    // Helper function to run code on UI thread and wait for result
    private fun <T> runOnUiThreadAndWait(block: () -> T): T {
        var result: T? = null
        val latch = CountDownLatch(1)

        runOnUiThread {
            result = block()
            latch.countDown()
        }

        latch.await()
        return result!!
    }



    private fun saveVideoToInternalStorage(sourcePath: String) {
        try {
            // 1. Đọc file video đã xuất
            val sourceFile = File(sourcePath)
            val inputStream = sourceFile.inputStream()

            // 2. Tạo file trong bộ nhớ trong
            val outputFile = File(filesDir, "live_wallpaper_video.mp4")
            val outputStream = FileOutputStream(outputFile)

            // 3. Copy dữ liệu
            inputStream.copyTo(outputStream)

            // 4. Đóng luồng
            inputStream.close()
            outputStream.close()

            // 5. Lưu đường dẫn (tương tự như cách bạn đã làm với URI)
            saveVideoPath(outputFile.absolutePath)

        } catch (e: Exception) {
            e.printStackTrace()
            runOnUiThread {
                Toast.makeText(this, "Lỗi khi lưu video: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Lưu đường dẫn video vào file cấu hình (như code ban đầu của bạn)
     */
    private fun saveVideoPath(videoPath: String) {
        try {
            openFileOutput("URL", Context.MODE_PRIVATE).use {
                it.write(videoPath.toByteArray())
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }
}
