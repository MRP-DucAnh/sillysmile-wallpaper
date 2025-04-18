package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.databinding.ItemWallpaperBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide
import kotlin.invoke

class WallpaperAdapter (private val context: Context) :
    BaseAdapter<WallpaperModel, ItemWallpaperBinding>() {

    override fun provideViewBinding(parent: ViewGroup): ItemWallpaperBinding {
        return ItemWallpaperBinding.inflate(LayoutInflater.from(parent.context),parent,false)
    }
    override fun binData(viewBinding: ItemWallpaperBinding, item: WallpaperModel) {
        super.binData(viewBinding, item)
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