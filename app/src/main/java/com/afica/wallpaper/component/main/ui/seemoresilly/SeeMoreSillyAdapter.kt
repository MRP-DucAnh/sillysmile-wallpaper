package com.afica.wallpaper.component.main.ui.seemoresilly

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter

import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.databinding.ItemImageBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class SeeMoreSillyAdapter 
 (private val context: Context) :
    BaseAdapter<LiveWallpaperModel, ItemImageBinding>() {
    private val itemHeights = mutableMapOf<String, Int>()


    override fun provideViewBinding(parent: ViewGroup): ItemImageBinding {
        return ItemImageBinding.inflate(LayoutInflater.from(parent.context),parent,false)
    }
    override fun binData(viewBinding: ItemImageBinding, item: LiveWallpaperModel) {
        super.binData(viewBinding, item)
        val heights = listOf( 440, 900)
        val key = item.id
        val height = itemHeights.getOrPut(key) { heights.random() }
        val layoutParams = viewBinding.imgWallpaper.layoutParams
        layoutParams.height = height
        viewBinding.imgWallpaper.requestLayout()
        viewBinding.imgWallpaper.requestLayout()
        viewBinding.apply {
            loadVideoThumbnailFromAssets(item.path, imgWallpaper)
            viewBinding.root.setSafeOnClickListener {
                onClick?.invoke(item)
            }
        }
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