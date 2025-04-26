package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Context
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
import com.google.android.exoplayer2.ui.PlayerView

class SillySmileAdapter(
    private val context: Context
) : BaseAdapter<LiveWallpaperModel, ItemLiveBinding>() {

    override fun provideViewBinding(parent: ViewGroup): ItemLiveBinding {
        return ItemLiveBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemLiveBinding, item: LiveWallpaperModel) {
        viewBinding.apply {
            // Ẩn hoàn toàn videoView và không khởi tạo ExoPlayer
            videoView.visibility = View.GONE
            imgWallpaper.visibility = View.VISIBLE

            // Giữ nguyên cách load thumbnail như cũ
            loadVideoThumbnailFromAssets(item.path, imgWallpaper)

            root.setSafeOnClickListener {
                onClick?.invoke(item)
            }
        }
    }

    // Giữ nguyên phương thức loadVideoThumbnailFromAssets như bạn yêu cầu
    private fun loadVideoThumbnailFromAssets(videoAssetPath: String, imageView: ImageView) {
        try {
            val afd = context.assets.openFd(videoAssetPath)
            val retriever = android.media.MediaMetadataRetriever()
            retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            val bitmap = retriever.getFrameAtTime(1_000_000) // 1s
            imageView.setImageBitmap(bitmap)
            retriever.release()
            afd.close()
        } catch (e: Exception) {
            e.printStackTrace()
            imageView.setImageResource(R.drawable.loading)
        }
    }
}