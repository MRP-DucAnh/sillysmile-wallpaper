package com.afica.wallpaper.component.main.ui.showlivewallpaper

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.databinding.ItemShowLiveBinding
import com.afica.wallpaper.databinding.ItemShowWallpaperBinding
import com.bumptech.glide.Glide

class ShowLivePagerAdapter (
    private val context: Context
) : BaseAdapter<LiveWallpaperModel, ItemShowLiveBinding>() {


    override fun provideViewBinding(parent: ViewGroup): ItemShowLiveBinding {
        return ItemShowLiveBinding.inflate(LayoutInflater.from(context),parent,false)
    }

    override fun binData(viewBinding: ItemShowLiveBinding, item: LiveWallpaperModel) {
        super.binData(viewBinding, item)
        // Bắt sự kiện click
        viewBinding.root.setOnClickListener {
            onClick?.invoke(item)
        }
        loadVideoThumbnailFromAssets(item.path, viewBinding.imgWallpaper)

    }

    fun getItemPath(position: Int): String? {
        return if (position in dataSet.indices) dataSet[position].path else null
    }

    fun getCurrentItem(position: Int): LiveWallpaperModel? {
        return if (position in dataSet.indices) dataSet[position] else null

    }



    private fun loadVideoThumbnailFromAssets(videoAssetPath: String, imageView: ImageView) {
        try {
            val afd = context.assets.openFd(videoAssetPath)
            val retriever = android.media.MediaMetadataRetriever()
            retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            val bitmap = retriever.getFrameAtTime(1_300_000) // 1s
            imageView.setImageBitmap(bitmap)
            retriever.release()
            afd.close()
        } catch (e: Exception) {
            e.printStackTrace()
            imageView.setImageResource(R.drawable.loading)
        }
    }

}