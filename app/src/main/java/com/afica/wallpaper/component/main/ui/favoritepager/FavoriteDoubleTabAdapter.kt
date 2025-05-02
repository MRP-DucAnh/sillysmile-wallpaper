package com.afica.wallpaper.component.main.ui.favoritepager

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.databinding.ItemDoubleWallpaper3Binding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide
import com.afica.wallpaper.R
import com.google.android.material.card.MaterialCardView

class FavoriteDoubleTabAdapter (
    private val context: Context) :
    BaseAdapter<DoubleWallpaperModel, ItemDoubleWallpaper3Binding>() {

    var isSelectionMode = false
    private val selectedItems = mutableSetOf<DoubleWallpaperModel>()
    var onLongSelectionChanged: ((isInSelection: Boolean) -> Unit)? = null
    override fun provideViewBinding(parent: ViewGroup): ItemDoubleWallpaper3Binding {
        return ItemDoubleWallpaper3Binding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemDoubleWallpaper3Binding, item: DoubleWallpaperModel) {
        super.binData(viewBinding, item)

        viewBinding.apply {
            // Load ảnh
            loadImageFromAssets(item.lockScreenPath, lockscreenWallpaper)
            loadImageFromAssets(item.homeScreenPath, homescreenWallpaper)

            // Hiển thị RadioButton nếu đang trong chế độ chọn
            isSelected.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            isSelected.isChecked = selectedItems.contains(item)

            // Đổi màu viền khi chọn
            cardView.strokeColor = if (selectedItems.contains(item)) {
                ContextCompat.getColor(context, R.color.tabTxtColor)
            } else {
                ContextCompat.getColor(context, R.color.stroke_color)
            }

            // Click thông thường hoặc chọn item
            root.setSafeOnClickListener {
                if (isSelectionMode) {
                    toggleItemSelection(item)
                    // Nếu không còn item nào được chọn, thoát chế độ chọn
                    if (selectedItems.isEmpty()) {
                        toggleSelectionMode(false)
                        onLongSelectionChanged?.invoke(false)
                    } else {
                        onLongSelectionChanged?.invoke(true)
                    }
                } else {
                    onClick?.invoke(item)
                }
            }

            // Long click để bật/tắt chế độ chọn
            root.setOnLongClickListener {
                if (isSelectionMode) {
                    // Đang chọn → thoát chọn
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
                    // Bắt đầu chế độ chọn
                    toggleSelectionMode(true)
                    toggleItemSelection(item)
                    onLongSelectionChanged?.invoke(true)
                }
                true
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


    fun toggleSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
        if (!enabled) selectedItems.clear()
        notifyDataSetChanged()
    }


    fun toggleItemSelection(item: DoubleWallpaperModel) {
        if (selectedItems.contains(item)) {
            selectedItems.remove(item)
        } else {
            selectedItems.add(item)
        }
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<DoubleWallpaperModel> = selectedItems.toList()

}