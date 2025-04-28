package com.afica.wallpaper.component.main.ui.seemoredouble

import android.content.Context
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.databinding.ItemDoubleWallpaper2Binding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class SeeMoreDoubleAdapter (
    private val context: Context) :
    BaseAdapter<DoubleWallpaperModel, ItemDoubleWallpaper2Binding>() {

    
    override fun provideViewBinding(parent: ViewGroup): ItemDoubleWallpaper2Binding {
        return ItemDoubleWallpaper2Binding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemDoubleWallpaper2Binding, item: DoubleWallpaperModel) {
        super.binData(viewBinding, item)
        viewBinding.apply {
            // Load ảnh ban đầu
            loadImageFromAssets(item.lockScreenPath, lockscreenWallpaper)
            loadImageFromAssets(item.homeScreenPath, homescreenWallpaper)


            // Xử lý click thông thường
            root.setSafeOnClickListener {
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