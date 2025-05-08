package com.afica.wallpaper.component.main.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.databinding.ItemSillySmileGroupBinding
import com.afica.wallpaper.utils.dpToPx
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import kotlin.random.Random

abstract class BaseSillySmileGroupAdapter<T>(
    private val context: Context
) : RecyclerView.Adapter<BaseSillySmileGroupAdapter<T>.GroupViewHolder>() {

    protected var groups: List<SillySmileGroup<T>> = emptyList()

    fun setData(items: List<T>) {
        groups = items.chunked(3).map { chunk ->
            SillySmileGroup(
                largeItem = chunk.getOrNull(0) ?: chunk.last(),
//                    chunk[0],

                smallItem1 = chunk.getOrNull(1) ?: chunk.last(),
//                    chunk.getOrNull(1),
//                    chunk.getOrNull(1) ?: chunk.last(),
                smallItem2 = chunk.getOrNull(2) ?: chunk.last(),
//                    chunk.getOrNull(2),

                isLargeOnLeft = Random.nextBoolean()
//                    if(chunk.getOrNull(1) == null || chunk.getOrNull(2) == null) true else Random.nextBoolean()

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
        bindGroup(holder.binding, group)
    }

    override fun getItemCount(): Int = groups.size

    private fun bindGroup(binding: ItemSillySmileGroupBinding, group: SillySmileGroup<T>) {
        val guideline = binding.guidelineVertical
        if (group.isLargeOnLeft) {
            guideline.setGuidelinePercent(0.6f)
            rearrangeConstraint(binding, largeLeft = true)
        } else {
            guideline.setGuidelinePercent(0.4f)
            rearrangeConstraint(binding, largeLeft = false)
        }

        loadThumbnail(context, group.largeItem, binding.imageLarge)
        if (group.smallItem1 != null){
            loadThumbnail(context, group.smallItem1, binding.imageSmall1)
        } else {
            binding.cardViewSmall1.visibility = View.GONE
        }

        if (group.smallItem2 != null){
            loadThumbnail(context, group.smallItem2, binding.imageSmall2)
        } else {
            binding.cardViewSmall2.visibility = View.GONE
        }


        binding.cardViewLarge.setSafeOnClickListener {
            onItemClick(group.largeItem)
        }
        binding.imageSmall1.setSafeOnClickListener {
            onItemClick(group.smallItem1)
        }
        binding.imageSmall2.setSafeOnClickListener {
            onItemClick(group.smallItem2)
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

    abstract fun loadThumbnail(context: Context, item: T?, imageView: ImageView)
    abstract fun onItemClick(item: T?)

    data class SillySmileGroup<T>(
        val largeItem: T?,
        val smallItem1: T?,
        val smallItem2: T?,
        val isLargeOnLeft: Boolean
    )
}
