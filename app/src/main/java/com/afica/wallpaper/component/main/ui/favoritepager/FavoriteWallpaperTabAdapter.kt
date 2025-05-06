package com.afica.wallpaper.component.main.ui.favoritepager

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.databinding.ItemWallpaper2Binding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class FavoriteWallpaperTabAdapter (
    private val context: Context
) :
    BaseAdapter<WallpaperModel, ItemWallpaper2Binding>() {
    private val itemHeights = mutableMapOf<String, Int>()

    var isSelectionMode = false
    private val selectedItems = mutableSetOf<WallpaperModel>()
    var onLongSelectionChanged: ((isInSelection: Boolean) -> Unit)? = null
    override fun provideViewBinding(parent: ViewGroup): ItemWallpaper2Binding {
        return ItemWallpaper2Binding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemWallpaper2Binding, item: WallpaperModel) {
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

        viewBinding.apply {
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


    fun toggleItemSelection(item: WallpaperModel) {
        if (selectedItems.contains(item)) {
            selectedItems.remove(item)
        } else {
            selectedItems.add(item)
        }
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<WallpaperModel> = selectedItems.toList()

}