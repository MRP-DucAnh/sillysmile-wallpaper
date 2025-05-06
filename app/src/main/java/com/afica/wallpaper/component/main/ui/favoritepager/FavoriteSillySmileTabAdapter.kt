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
    private val itemHeights = mutableMapOf<String, Int>()
    var isSelectionMode = false
    private val selectedItems = mutableSetOf<LiveWallpaperModel>()
    var onLongSelectionChanged: ((isInSelection: Boolean) -> Unit)? = null
    override fun provideViewBinding(parent: ViewGroup): ItemSillySmileBinding {
        return ItemSillySmileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemSillySmileBinding, item: LiveWallpaperModel) {
        super.binData(viewBinding, item)

        // Lưu hoặc lấy chiều cao đã random trước đó
        val heights = listOf(440, 900)
        val key = item.id
        val height = itemHeights.getOrPut(key) { heights.random() }
        val layoutParams = viewBinding.imgWallpaper.layoutParams
        layoutParams.height = height
        viewBinding.imgWallpaper.layoutParams = layoutParams
        viewBinding.imgWallpaper.requestLayout()

        viewBinding.apply {
            loadVideoThumbnailFromAssets(item.path, imgWallpaper)
            viewBinding.root.setSafeOnClickListener {
                onClick?.invoke(item)
            }
        }

        // (Phần còn lại giữ nguyên)
        viewBinding.apply {
            isSelected.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            isSelected.isChecked = selectedItems.contains(item)

            cardView.strokeColor = if (selectedItems.contains(item)) {
                ContextCompat.getColor(context, R.color.tabTxtColor)
            } else {
                ContextCompat.getColor(context, R.color.stroke_color)
            }

            root.setSafeOnClickListener {
                if (isSelectionMode) {
                    toggleItemSelection(item)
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

            root.setOnLongClickListener {
                if (isSelectionMode) {
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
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