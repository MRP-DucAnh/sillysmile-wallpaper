package com.afica.wallpaper.component.main.ui.preview

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.R
import com.afica.wallpaper.databinding.ItemDoubleWallpaperPreviewBinding
import com.bumptech.glide.Glide

class DoubleWallpaperPreviewAdapter(
    private val lockScreenPath: String,
    private val homeScreenPath: String
) : RecyclerView.Adapter<DoubleWallpaperPreviewAdapter.WallpaperViewHolder>() {

    private val items = listOf(lockScreenPath, homeScreenPath)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WallpaperViewHolder {
        val binding = ItemDoubleWallpaperPreviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WallpaperViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WallpaperViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    inner class WallpaperViewHolder(private val binding: ItemDoubleWallpaperPreviewBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(imagePath: String, position: Int) {
            Glide.with(binding.imageView)
                .load(imagePath)
                .into(binding.imageView)

            if (position == 0) { // LockScreen → hiện mũi tên
                binding.arrowUp.visibility = View.VISIBLE
                val blinkAnim = AnimationUtils.loadAnimation(binding.root.context, R.anim.blink)
                binding.arrowUp.startAnimation(blinkAnim)
            } else { // HomeScreen → ẩn mũi tên
                binding.arrowUp.clearAnimation()
                binding.arrowUp.visibility = View.GONE
            }
        }
    }
}
