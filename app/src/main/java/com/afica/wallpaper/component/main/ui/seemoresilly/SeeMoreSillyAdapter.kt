package com.afica.wallpaper.component.main.ui.seemoresilly

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter

import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.databinding.ItemImageBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class SeeMoreSillyAdapter(
    private val context: Context,
    private var recyclerWidth: Int
) : BaseAdapter<LiveWallpaperModel, ItemImageBinding>() {

    override fun provideViewBinding(parent: ViewGroup): ItemImageBinding {
        return ItemImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemImageBinding, item: LiveWallpaperModel) {
        super.binData(viewBinding, item)

        val position = dataSet.indexOf(item)

        applyItemSize(viewBinding, position)

        viewBinding.apply {
            loadVideoThumbnailFromAssets(item.path, imgWallpaper)
            root.setSafeOnClickListener {
                onClick?.invoke(item)
            }
        }
    }

    private fun applyItemSize(viewBinding: ItemImageBinding, position: Int) {
        val spacing = dpToPx(4) * 4
        val availableWidth = recyclerWidth - spacing

        val unitWidth = availableWidth / 5f
        val bigWidth = (unitWidth * 3).toInt()
        val smallWidth = (unitWidth * 2).toInt()

        val imageView = viewBinding.imgWallpaper
        val layoutParams = imageView.layoutParams

        if (position % 3 == 0) {
            layoutParams.width = bigWidth
            layoutParams.height = bigWidth * 328 / 190
        } else {
            layoutParams.width = smallWidth
            layoutParams.height = smallWidth * 160 / 130
        }

        imageView.layoutParams = layoutParams
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    private fun loadVideoThumbnailFromAssets(videoAssetPath: String, imageView: ImageView) {
        try {
            val afd = context.assets.openFd(videoAssetPath)
            val retriever = android.media.MediaMetadataRetriever()
            retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            val bitmap = retriever.getFrameAtTime(1_300_000)
            imageView.setImageBitmap(bitmap)
            retriever.release()
            afd.close()
        } catch (e: Exception) {
            e.printStackTrace()
            imageView.setImageResource(R.drawable.loading)
        }
    }

    fun updateRecyclerWidth(newWidth: Int) {
        recyclerWidth = newWidth
    }

}
