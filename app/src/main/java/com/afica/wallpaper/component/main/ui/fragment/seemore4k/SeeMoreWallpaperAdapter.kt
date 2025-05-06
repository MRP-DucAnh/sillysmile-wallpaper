package com.afica.wallpaper.component.main.ui.fragment.seemore4k

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.databinding.ItemImageBinding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class SeeMoreWallpaperAdapter (private val context: Context) :
    BaseAdapter<WallpaperModel, ItemImageBinding>() {
    private val itemHeights = mutableMapOf<String, Int>()
    override fun provideViewBinding(parent: ViewGroup): ItemImageBinding {
        return ItemImageBinding.inflate(LayoutInflater.from(parent.context),parent,false)
    }
    override fun binData(viewBinding: ItemImageBinding, item: WallpaperModel) {
        super.binData(viewBinding, item)
        val heights = listOf( 440, 900)
        val key = item.id
        val height = itemHeights.getOrPut(key) { heights.random() }
        val layoutParams = viewBinding.imgWallpaper.layoutParams
        layoutParams.height = height
        viewBinding.imgWallpaper.requestLayout()
        viewBinding.apply {
            loadImageFromAssets(item.path, imgWallpaper)
            viewBinding.root.setSafeOnClickListener {
                onClick?.invoke(item)
            }
        }
    }
    private fun loadImageFromAssets(assetPath: String, imageView: ImageView) {
        Glide.with(imageView.context)
            .load(assetPath)
            .placeholder(R.drawable.loading)
            .error(R.drawable.loading)
            .into(imageView)
    }

}