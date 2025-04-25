package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.databinding.ItemLiveBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.PlayerView

class SillySmileAdapter(
    private val context: Context,
    private val maxPlayingCount: Int = 3
) : BaseAdapter<LiveWallpaperModel, ItemLiveBinding>() {

    private val playingPlayers = mutableMapOf<Int, ExoPlayer>()
    private var currentPlayingPosition = RecyclerView.NO_POSITION

    override fun provideViewBinding(parent: ViewGroup): ItemLiveBinding {
        return ItemLiveBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemLiveBinding, item: LiveWallpaperModel) {
        val position = getItemPosition(item)

        viewBinding.apply {
            if (position == currentPlayingPosition) {
                imgWallpaper.visibility = View.GONE
                videoView.visibility = View.VISIBLE
                playVideo(item.path, position, videoView)
            } else {
                videoView.visibility = View.GONE
                imgWallpaper.visibility = View.VISIBLE
                loadVideoThumbnailFromAssets(item.path, imgWallpaper)
            }

            root.setSafeOnClickListener {
                onClick?.invoke(item)
            }
        }
    }

    private fun playVideo(assetPath: String, position: Int, playerView: PlayerView) {
        if (playingPlayers.containsKey(position)) return

        val assetUri = Uri.parse("asset:///" + assetPath.removePrefix("file:///android_asset/"))

        val player = ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(assetUri))
            prepare()
            repeatMode = ExoPlayer.REPEAT_MODE_ALL
            volume = 0f
            prepare()
            playWhenReady = true
        }

        playerView.player = player
        playingPlayers[position] = player

        // Dọn dẹp nếu vượt quá số lượng cho phép
        if (playingPlayers.size > maxPlayingCount) {
            val oldestEntry = playingPlayers.entries.first()
            oldestEntry.value.release()
            playingPlayers.remove(oldestEntry.key)
        }
    }

    fun onViewVisible(position: Int) {
        if (currentPlayingPosition != position) {
            currentPlayingPosition = position
            notifyDataSetChanged()
        }
    }

    fun stopAllPlayers() {
        playingPlayers.values.forEach { it.release() }
        playingPlayers.clear()
        currentPlayingPosition = RecyclerView.NO_POSITION
    }

    private fun loadVideoThumbnailFromAssets(videoAssetPath: String, imageView: ImageView) {
        try {
            val afd = context.assets.openFd("$videoAssetPath")
            val retriever = android.media.MediaMetadataRetriever()
            retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            val bitmap = retriever.getFrameAtTime(1_000_000) // 1s
            imageView.setImageBitmap(bitmap)
            retriever.release()
        } catch (e: Exception) {
            e.printStackTrace()
            imageView.setImageResource(R.drawable.loading)
        }
    }

}

