package com.afica.wallpaper.component.main.ui.favoritepager

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.component.main.adapter.BaseSillySmileGroupAdapter2
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel

import com.afica.wallpaper.databinding.ItemSillySmileBinding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class FavoriteSillySmileTabAdapter (
    private val context: Context,
    private var onClick: (LiveWallpaperModel) -> Unit
) :
    BaseSillySmileGroupAdapter2<LiveWallpaperModel>(context) {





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

    override fun loadThumbnail(
        context: Context,
        item: LiveWallpaperModel?,
        imageView: ImageView
    ) {
        if (item != null){
            try {
                val afd = context.assets.openFd(item.path)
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

    override fun onItemClick(item: LiveWallpaperModel?) {
        if (item != null){
            onClick.invoke(item)
        }
    }


}