package com.afica.wallpaper.component.main.ui.fragment.viewwallpaper

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.databinding.ItemShowWallpaperBinding
import com.bumptech.glide.Glide

class ShowPagerAdapter(
    private val context: Context
) : BaseAdapter<WallpaperModel, ItemShowWallpaperBinding>() {


    override fun provideViewBinding(parent: ViewGroup): ItemShowWallpaperBinding {
        return ItemShowWallpaperBinding.inflate(LayoutInflater.from(context),parent,false)
    }

    override fun binData(viewBinding: ItemShowWallpaperBinding, item: WallpaperModel) {
        super.binData(viewBinding, item)
        Glide.with(context).load(item.path).into(viewBinding.imgWallpaper)
        // Bắt sự kiện click
        viewBinding.root.setOnClickListener {
            onClick?.invoke(item)
        }

        viewBinding.tvStyle.text = item.style
    }

    fun getItemPath(position: Int): String? {
        return if (position in dataSet.indices) dataSet[position].path else null
    }


    fun getCurrentItem(position: Int): WallpaperModel? {
        return if (position in dataSet.indices) dataSet[position] else null

    }

}