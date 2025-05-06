package com.afica.wallpaper.utils.video

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMuxer
import android.util.Log
import java.io.File
import java.nio.ByteBuffer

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
    private val iFrameInterval = 1 // seconds between key frames

    private lateinit var mediaCodec: MediaCodec
    private lateinit var mediaMuxer: MediaMuxer
    private var trackIndex = -1
    private var muxerStarted = false
    private var presentationTimeUs = 0L

    @Synchronized
    fun start() {
        try {
            val codecInfo = selectCodec(mimeType) ?: throw RuntimeException("No suitable codec found")
            val capabilities = codecInfo.getCapabilitiesForType(mimeType)
            val supportedColorFormats = capabilities.colorFormats

            val colorFormat = when {
                supportedColorFormats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar) ->
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
                supportedColorFormats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar) ->
                    MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
                else -> throw RuntimeException("No supported YUV420 color format found")
            }

            val format = MediaFormat.createVideoFormat(mimeType, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
                setInteger(MediaFormat.KEY_BIT_RATE, bitRate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, iFrameInterval)
            }



            mediaCodec = MediaCodec.createEncoderByType(mimeType).apply {
                configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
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
            val inputBufferIndex = mediaCodec.dequeueInputBuffer(TIMEOUT_USEC)
            if (inputBufferIndex >= 0) {
                val inputBuffer = mediaCodec.getInputBuffer(inputBufferIndex) ?: return
                inputBuffer.clear()

                val yuvData = convertBitmapToNV21(bitmap)
                inputBuffer.put(yuvData)

                mediaCodec.queueInputBuffer(
                    inputBufferIndex,
                    0,
                    yuvData.size,
                    presentationTimeUs,
                    0
                )
                presentationTimeUs += 1_000_000 / fps
            }

            drainEncoder(false)
        } catch (e: Exception) {
            Log.e("SurfaceVideoEncoder", "Error encoding frame: ${e.message}")
        }
    }

    @Synchronized
    fun stop(onStopped: () -> Unit) {
        try {
            // Signal end of stream
            val inputBufferIndex = mediaCodec.dequeueInputBuffer(TIMEOUT_USEC)
            if (inputBufferIndex >= 0) {
                mediaCodec.queueInputBuffer(
                    inputBufferIndex,
                    0,
                    0,
                    presentationTimeUs,
                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                )
            }

            // Drain remaining output
            drainEncoder(true)

            // Release resources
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

    private fun convertBitmapToNV21(bitmap: Bitmap): ByteArray {
        val argb = IntArray(width * height)
        bitmap.getPixels(argb, 0, width, 0, 0, width, height)

        val yuv = ByteArray(width * height * 3 / 2)
        val yIndex = 0
        val uvIndex = width * height

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = argb[y * width + x]
                val r = (pixel shr 16) and 0xff
                val g = (pixel shr 8) and 0xff
                val b = pixel and 0xff

                // Convert to YUV
                val yValue = (66 * r + 129 * g + 25 * b + 128 shr 8) + 16
                yuv[yIndex + y * width + x] = yValue.toByte()

                if (y % 2 == 0 && x % 2 == 0) {
                    val u = (-38 * r - 74 * g + 112 * b + 128 shr 8) + 128
                    val v = (112 * r - 94 * g - 18 * b + 128 shr 8) + 128
                    yuv[uvIndex + (y / 2) * width + (x and 1.inv())] = u.toByte()
                    yuv[uvIndex + (y / 2) * width + (x and 1.inv()) + 1] = v.toByte()
                }
            }
        }
        return yuv
    }

    private fun selectCodec(mimeType: String): MediaCodecInfo? {
        val codecCount = MediaCodecList.getCodecCount()
        for (i in 0 until codecCount) {
            val codecInfo = MediaCodecList.getCodecInfoAt(i)

            if (!codecInfo.isEncoder) {
                continue
            }

            val types = codecInfo.supportedTypes
            for (type in types) {
                if (type.equals(mimeType, ignoreCase = true)) {
                    return codecInfo
                }
            }
        }
        return null
    }

}