package com.afica.wallpaper.component.main.ui.seemoresilly

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.R
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.databinding.ItemSillySmileGroupBinding
import com.afica.wallpaper.utils.dpToPx
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import kotlin.random.Random

class SillySmileGroupAdapter(
    private val context: Context
) : RecyclerView.Adapter<SillySmileGroupAdapter.GroupViewHolder>() {

    var groups: List<SillySmileGroup> = emptyList()
    var onClick: ((LiveWallpaperModel) -> Unit)? = null

    fun setData(items: List<LiveWallpaperModel>) {
        groups = items.chunked(3).map { chunk ->
            SillySmileGroup(
                largeItem = chunk.getOrNull(0) ?: chunk.last(),
                smallItem1 = chunk.getOrNull(1) ?: chunk.last(),
                smallItem2 = chunk.getOrNull(2) ?: chunk.last(),
                isLargeOnLeft = Random.nextBoolean() // Hoặc random hoán đổi
            )
        }
        notifyDataSetChanged()
    }

    inner class GroupViewHolder(val binding: ItemSillySmileGroupBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemSillySmileGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        val group = groups[position]
        val binding = holder.binding

        bindGroup(binding, group)
    }

    override fun getItemCount(): Int = groups.size

    private fun bindGroup(binding: ItemSillySmileGroupBinding, group: SillySmileGroup) {
        val parentLayout = binding.root
        val guideline = binding.guidelineVertical

        if (group.isLargeOnLeft) {
            guideline.setGuidelinePercent(0.6f)
            rearrangeConstraint(binding, largeLeft = true)
        } else {
            guideline.setGuidelinePercent(0.4f)
            rearrangeConstraint(binding, largeLeft = false)
        }

        loadVideoThumbnailFromAssets(group.largeItem.path, binding.imageLarge)
        loadVideoThumbnailFromAssets(group.smallItem1.path, binding.imageSmall1)
        loadVideoThumbnailFromAssets(group.smallItem2.path, binding.imageSmall2)

        binding.cardViewLarge.setSafeOnClickListener {
            onClick?.invoke(group.largeItem)
        }
        binding.imageSmall1.setSafeOnClickListener {
            onClick?.invoke(group.smallItem1)
        }
        binding.imageSmall2.setSafeOnClickListener {
            onClick?.invoke(group.smallItem2)
        }
    }

    private fun rearrangeConstraint(binding: ItemSillySmileGroupBinding, largeLeft: Boolean) {
        val set = ConstraintSet()
        set.clone(binding.root)
        val margin = 5.dpToPx()

        val cardViewLarge = binding.cardViewLarge
        val cardViewSmall1 = binding.cardViewSmall1
        val cardViewSmall2 = binding.cardViewSmall2
        val guideline = binding.guidelineVertical

        if (largeLeft) {
            set.clear(cardViewLarge.id, ConstraintSet.START)
            set.clear(cardViewLarge.id, ConstraintSet.END)
            set.connect(cardViewLarge.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            set.connect(cardViewLarge.id, ConstraintSet.END, guideline.id, ConstraintSet.START, margin)

            set.clear(cardViewSmall1.id, ConstraintSet.START)
            set.clear(cardViewSmall1.id, ConstraintSet.END)
            set.connect(cardViewSmall1.id, ConstraintSet.START, guideline.id, ConstraintSet.END, margin)
            set.connect(cardViewSmall1.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)

            set.clear(cardViewSmall2.id, ConstraintSet.START)
            set.clear(cardViewSmall2.id, ConstraintSet.END)
            set.connect(cardViewSmall2.id, ConstraintSet.START, guideline.id, ConstraintSet.END, margin)
            set.connect(cardViewSmall2.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
        } else {
            set.clear(cardViewLarge.id, ConstraintSet.START)
            set.clear(cardViewLarge.id, ConstraintSet.END)
            set.connect(cardViewLarge.id, ConstraintSet.START, guideline.id, ConstraintSet.END, margin)
            set.connect(cardViewLarge.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)

            set.clear(cardViewSmall1.id, ConstraintSet.START)
            set.clear(cardViewSmall1.id, ConstraintSet.END)
            set.connect(cardViewSmall1.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            set.connect(cardViewSmall1.id, ConstraintSet.END, guideline.id, ConstraintSet.START, margin)

            set.clear(cardViewSmall2.id, ConstraintSet.START)
            set.clear(cardViewSmall2.id, ConstraintSet.END)
            set.connect(cardViewSmall2.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            set.connect(cardViewSmall2.id, ConstraintSet.END, guideline.id, ConstraintSet.START, margin)
        }

        set.applyTo(binding.root)
    }

    private fun loadVideoThumbnailFromAssets(videoAssetPath: String, imageView: ImageView) {
        try {
            val afd = context.assets.openFd(videoAssetPath)
            val retriever = android.media.MediaMetadataRetriever()
            retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            val bitmap = retriever.getFrameAtTime(1_300_000)
            imageView.setImageBitmap(bitmap)
            retriever.release()
            afd.close()
        } catch (e: Exception) {
            e.printStackTrace()
            imageView.setImageResource(R.drawable.loading)
        }
    }
}
