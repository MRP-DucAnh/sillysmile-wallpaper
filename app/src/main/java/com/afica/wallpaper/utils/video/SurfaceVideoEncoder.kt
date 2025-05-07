package com.afica.wallpaper.utils.video

import android.graphics.Bitmap
import android.graphics.Rect
import android.media.*
import android.util.Log
import android.view.Surface
import java.io.File

class SurfaceVideoEncoder(
    private val width: Int,
    private val height: Int,
    private val fps: Int,
    private val outputFile: File
) {
    companion object {
        private const val TIMEOUT_USEC = 10000L
    }

    private val mimeType = "video/avc"
    private val bitRate = 4_000_000
    private val iFrameInterval = 1

    private lateinit var mediaCodec: MediaCodec
    private lateinit var mediaMuxer: MediaMuxer
    private lateinit var inputSurface: Surface

    private var trackIndex = -1
    private var muxerStarted = false
    private var presentationTimeUs = 0L

    @Synchronized
    fun start() {
        try {
            val safeWidth = 720
            val safeHeight = 1280
            val safeFps = 30
            val safeBitrate = 2_000_000

            val format = MediaFormat.createVideoFormat(mimeType, safeWidth, safeHeight).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, safeBitrate)
                setInteger(MediaFormat.KEY_FRAME_RATE, safeFps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }


            mediaCodec = MediaCodec.createEncoderByType(mimeType).apply {
                configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                inputSurface = createInputSurface()
                start()
            }

            mediaMuxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        } catch (e: Exception) {
            throw RuntimeException("Failed to initialize encoder: ${e.message}", e)
        }
    }

    @Synchronized
    fun encodeFrame(bitmap: Bitmap) {
        try {
            val canvas = inputSurface.lockCanvas(null)

            // Scale bitmap phù hợp kích thước inputSurface
            val dstRect = Rect(0, 0, canvas.width, canvas.height)
            canvas.drawBitmap(bitmap, null, dstRect, null)

            inputSurface.unlockCanvasAndPost(canvas)

            presentationTimeUs += 1_000_000 / fps
            drainEncoder(false)
        } catch (e: Exception) {
            Log.e("SurfaceVideoEncoder", "Error encoding frame: ${e.message}")
        }
    }

    @Synchronized
    fun stop(onStopped: () -> Unit) {
        try {
            drainEncoder(true)

            inputSurface.release()

            if (muxerStarted) {
                mediaMuxer.stop()
                mediaMuxer.release()
            }
            mediaCodec.stop()
            mediaCodec.release()

            onStopped()
        } catch (e: Exception) {
            Log.e("SurfaceVideoEncoder", "Error stopping encoder: ${e.message}")
            onStopped()
        }
    }

    private fun drainEncoder(endOfStream: Boolean) {
        val bufferInfo = MediaCodec.BufferInfo()
        if (endOfStream) {
            mediaCodec.signalEndOfInputStream()
        }

        while (true) {
            val outputBufferIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, TIMEOUT_USEC)
            when {
                outputBufferIndex == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) break
                }
                outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (muxerStarted) {
                        throw RuntimeException("format changed twice")
                    }
                    val newFormat = mediaCodec.outputFormat
                    trackIndex = mediaMuxer.addTrack(newFormat)
                    mediaMuxer.start()
                    muxerStarted = true
                }
                outputBufferIndex >= 0 -> {
                    val outputBuffer = mediaCodec.getOutputBuffer(outputBufferIndex) ?: break

                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                        bufferInfo.size = 0
                    }

                    if (bufferInfo.size > 0 && muxerStarted) {
                        outputBuffer.position(bufferInfo.offset)
                        outputBuffer.limit(bufferInfo.offset + bufferInfo.size)
                        mediaMuxer.writeSampleData(trackIndex, outputBuffer, bufferInfo)
                    }

                    mediaCodec.releaseOutputBuffer(outputBufferIndex, false)

                    if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                        break
                    }
                }
            }
        }
    }
}
