package com.afica.wallpaper.utils.video

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.nio.ByteBuffer

class SurfaceVideoEncoder(
    private val width: Int,
    private val height: Int,
    private val fps: Int,
    private val outputFile: File
) {
    private val mimeType = "video/avc"
    private val bitRate = 4_000_000

    private lateinit var mediaCodec: MediaCodec
    private lateinit var mediaMuxer: MediaMuxer
    private var trackIndex = -1
    private var muxerStarted = false
    private var presentationTimeUs = 0L

    fun start() {
        val format = MediaFormat.createVideoFormat(mimeType, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
            setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        mediaCodec = MediaCodec.createEncoderByType(mimeType).apply {
            configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            start()
        }

        mediaMuxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    }

    fun encodeFrame(bitmap: Bitmap) {
        val inputBufferIndex = mediaCodec.dequeueInputBuffer(10000)
        if (inputBufferIndex >= 0) {
            val inputBuffer: ByteBuffer? = mediaCodec.getInputBuffer(inputBufferIndex)
            inputBuffer?.clear()

            val yuvData = convertBitmapToYUV420(bitmap)
            inputBuffer?.put(yuvData)

            mediaCodec.queueInputBuffer(
                inputBufferIndex,
                0,
                yuvData.size,
                presentationTimeUs,
                0
            )
            presentationTimeUs += 1_000_000 / fps
        }

        val bufferInfo = MediaCodec.BufferInfo()
        var outputBufferIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0)
        while (outputBufferIndex >= 0) {
            val outputBuffer = mediaCodec.getOutputBuffer(outputBufferIndex) ?: break
            if (!muxerStarted) {
                val format = mediaCodec.outputFormat
                trackIndex = mediaMuxer.addTrack(format)
                mediaMuxer.start()
                muxerStarted = true
            }
            if (muxerStarted) {
                mediaMuxer.writeSampleData(trackIndex, outputBuffer, bufferInfo)
            }
            mediaCodec.releaseOutputBuffer(outputBufferIndex, false)
            outputBufferIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0)
        }
    }

    fun stop(onStopped: () -> Unit) {
        // ❌ XÓA dòng này vì nó chỉ dành cho Surface input
        // mediaCodec.signalEndOfInputStream()

        // ✅ Gửi một frame rỗng để báo end-of-stream đúng cách cho input buffer
        val inputBufferIndex = mediaCodec.dequeueInputBuffer(10000)
        if (inputBufferIndex >= 0) {
            mediaCodec.queueInputBuffer(
                inputBufferIndex,
                0,
                0,
                presentationTimeUs,
                MediaCodec.BUFFER_FLAG_END_OF_STREAM
            )
        }

        // Đợi ghi hết output còn lại
        val bufferInfo = MediaCodec.BufferInfo()
        var outputBufferIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0)
        while (outputBufferIndex >= 0) {
            val outputBuffer = mediaCodec.getOutputBuffer(outputBufferIndex)
            if (bufferInfo.size > 0 && muxerStarted) {
                mediaMuxer.writeSampleData(trackIndex, outputBuffer!!, bufferInfo)
            }
            mediaCodec.releaseOutputBuffer(outputBufferIndex, false)
            outputBufferIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0)
        }

        mediaCodec.stop()
        mediaCodec.release()
        mediaMuxer.stop()
        mediaMuxer.release()
        onStopped()
    }


    private fun convertBitmapToYUV420(bitmap: Bitmap): ByteArray {
        val argb = IntArray(width * height)
        bitmap.getPixels(argb, 0, width, 0, 0, width, height)
        val yuv = ByteArray(width * height * 3 / 2)

        var yIndex = 0
        var uIndex = width * height
        var vIndex = uIndex + (width * height) / 4

        for (j in 0 until height) {
            for (i in 0 until width) {
                val rgb = argb[j * width + i]

                val r = (rgb shr 16) and 0xFF
                val g = (rgb shr 8) and 0xFF
                val b = rgb and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128

                yuv[yIndex++] = y.coerceIn(0, 255).toByte()

                if (j % 2 == 0 && i % 2 == 0) {
                    yuv[uIndex++] = u.coerceIn(0, 255).toByte()
                    yuv[vIndex++] = v.coerceIn(0, 255).toByte()
                }
            }
        }

        return yuv
    }
}