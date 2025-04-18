package com.afica.wallpaper.component.main.ui.bottombarfragment.home

import android.content.Context
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.ImageView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.databinding.ItemDoubleWallpaperBinding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class DoubleWallpaperAdapter(private val context: Context) :
    BaseAdapter<DoubleWallpaperModel, ItemDoubleWallpaperBinding>() {

    private var isShowingLockScreen = true // Mặc định hiển thị lockscreen

    override fun provideViewBinding(parent: ViewGroup): ItemDoubleWallpaperBinding {
        return ItemDoubleWallpaperBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemDoubleWallpaperBinding, item: DoubleWallpaperModel) {
        super.binData(viewBinding, item)
        viewBinding.apply {
            // Load ảnh ban đầu
            loadImageFromAssets(item.lockScreenPath, lockscreenWallpaper)
            loadImageFromAssets(item.homeScreenPath, homescreenWallpaper)

            // Ẩn homescreen mặc định
            homescreenWallpaper.alpha = 0f

            // Xử lý long press để chuyển đổi giữa lockscreen và homescreen
            root.setOnLongClickListener {
                toggleWallpaperVisibility(lockscreenWallpaper, homescreenWallpaper)
                true // Return true để ngăn sự kiện click thông thường
            }

            // Reset về trạng thái ban đầu khi thả tay
            root.setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_UP || event.action == MotionEvent.ACTION_CANCEL) {
                    resetWallpaperVisibility(lockscreenWallpaper, homescreenWallpaper)
                }
                false // Không xử lý sự kiện touch, chỉ dùng để bắt ACTION_UP
            }

            // Xử lý click thông thường
            root.setSafeOnClickListener {
                onClick?.invoke(item)
            }
        }
    }

    private fun toggleWallpaperVisibility(lockScreen: ImageView, homeScreen: ImageView) {
        if (isShowingLockScreen) {
            // Hiển thị homescreen, ẩn lockscreen
            homeScreen.animate().alpha(1f).setDuration(300).start()
            lockScreen.animate().alpha(0f).setDuration(300).start()
        } else {
            // Hiển thị lockscreen, ẩn homescreen
            lockScreen.animate().alpha(1f).setDuration(300).start()
            homeScreen.animate().alpha(0f).setDuration(300).start()
        }
        isShowingLockScreen = !isShowingLockScreen
    }

    private fun resetWallpaperVisibility(lockScreen: ImageView, homeScreen: ImageView) {
        // Reset về trạng thái ban đầu (chỉ hiện lockscreen)
        lockScreen.animate().alpha(1f).setDuration(300).start()
        homeScreen.animate().alpha(0f).setDuration(300).start()
        isShowingLockScreen = true
    }

    private fun loadImageFromAssets(assetPath: String, imageView: ImageView) {
        Glide.with(imageView.context)
            .load(assetPath)
            .placeholder(R.drawable.loading)
            .error(R.drawable.loading)
            .into(imageView)
    }
}