package com.afica.wallpaper.component.main.ui.favoritepager

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.afica.wallpaper.R
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.data.domain.LiveWallpaperModel

import com.afica.wallpaper.databinding.ItemSillySmileBinding

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.bumptech.glide.Glide

class FavoriteSillySmileTabAdapter (
    private val context: Context
) :
    BaseAdapter<LiveWallpaperModel, ItemSillySmileBinding>() {

    var isSelectionMode = false
    private val selectedItems = mutableSetOf<LiveWallpaperModel>()
    var onLongSelectionChanged: ((isInSelection: Boolean) -> Unit)? = null
    override fun provideViewBinding(parent: ViewGroup): ItemSillySmileBinding {
        return ItemSillySmileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemSillySmileBinding, item: LiveWallpaperModel) {
        super.binData(viewBinding, item)

        val layoutParams = viewBinding.imgWallpaper.layoutParams
        val heights = listOf( 440, 900)
        layoutParams.height = heights.random()
        viewBinding.imgWallpaper.layoutParams = layoutParams
        viewBinding.imgWallpaper.requestLayout()
        viewBinding.apply {
            loadVideoThumbnailFromAssets(item.path, imgWallpaper)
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


    fun toggleSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
        if (!enabled) selectedItems.clear()
        notifyDataSetChanged()
    }


    fun toggleItemSelection(item: LiveWallpaperModel) {
        if (selectedItems.contains(item)) {
            selectedItems.remove(item)
        } else {
            selectedItems.add(item)
        }
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<LiveWallpaperModel> = selectedItems.toList()

}