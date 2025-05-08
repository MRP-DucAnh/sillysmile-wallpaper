package com.afica.wallpaper.component.main.ui.fragment.seemore4k

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.component.main.adapter.BaseSillySmileGroupAdapter
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.databinding.ItemImageBinding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class SeeMoreWallpaperAdapter (private val context: Context,
                               private var onClick: (WallpaperModel) -> Unit // <-- thêm dòng này
) :
    BaseSillySmileGroupAdapter<WallpaperModel>(context) {



    override fun loadThumbnail(
        context: Context,
        item: WallpaperModel?,
        imageView: ImageView
    ) {
        Glide.with(imageView.context)
            .load(item?.path)
            .placeholder(R.drawable.loading)
            .error(R.drawable.loading)
            .into(imageView)
    }

    override fun onItemClick(item: WallpaperModel?) {
        if (item != null){
            onClick.invoke(item)
        }
    }

}