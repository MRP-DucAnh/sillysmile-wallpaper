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
import com.afica.wallpaper.databinding.ItemWallpaper2Binding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class FavoriteWallpaperTabAdapter (
    private val context: Context,
    private var onClick: (WallpaperModel) -> Unit

) :
    BaseSillySmileGroupAdapter2<WallpaperModel>(context) {


    override fun loadThumbnail(
        context: Context,
        item: WallpaperModel?,
        imageView: ImageView
    ) {
        if (item!= null){
            Glide.with(imageView.context)
                .load(item.path)
                .placeholder(R.drawable.loading)
                .error(R.drawable.loading)
                .into(imageView)
        }
    }

    override fun onItemClick(item: WallpaperModel?) {
        if (item != null){
            onClick.invoke(item)
        }
    }


}