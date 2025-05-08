package com.afica.wallpaper.component.main.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.R
import com.afica.wallpaper.data.domain.LiveWallpaperModel

import com.afica.wallpaper.databinding.ItemSillySmileGroup2Binding
import com.afica.wallpaper.utils.dpToPx
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import kotlin.random.Random

abstract class BaseSillySmileGroupAdapter2<T>(
    private val context: Context
) : RecyclerView.Adapter<BaseSillySmileGroupAdapter2<T>.GroupViewHolder>() {

    protected var groups: List<SillySmileGroup<T>> = emptyList()
    private val selectedItems = mutableSetOf<T>()
    var isSelectionMode = false
    var onLongSelectionChanged: ((isInSelection: Boolean) -> Unit)? = null

    fun setData(items: List<T>) {
        groups = items.chunked(3).map { chunk ->
            SillySmileGroup(
                largeItem = chunk[0],
                smallItem1 = chunk.getOrNull(1),
                smallItem2 = chunk.getOrNull(2),
                isLargeOnLeft = if(chunk.getOrNull(1) == null || chunk.getOrNull(2) == null) true else Random.nextBoolean()
            )
        }
        notifyDataSetChanged()
    }

    inner class GroupViewHolder(val binding: ItemSillySmileGroup2Binding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemSillySmileGroup2Binding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        val group = groups[position]
        bindGroup(holder.binding, group)
    }

    override fun getItemCount(): Int = groups.size

    private fun bindGroup(binding: ItemSillySmileGroup2Binding, group: SillySmileGroup<T>) {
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
            if (isSelectionMode) {
                if (group.largeItem !=null){
                    toggleItemSelection(group.largeItem)
                }
                if (selectedItems.isEmpty()) {
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
                    
                    onLongSelectionChanged?.invoke(true)
                }
            } else {
                onItemClick(group.largeItem)
            }
        }
        
        binding.cardViewSmall1.setSafeOnClickListener {
            if (isSelectionMode) {
                group.smallItem1?.let { toggleItemSelection(it) }
                if (selectedItems.isEmpty()) {
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
                    onLongSelectionChanged?.invoke(true)
                }
            } else {
                onItemClick(group.smallItem1)
            }
        }
        
        binding.cardViewSmall2.setSafeOnClickListener {
            if (isSelectionMode) {
                group.smallItem2?.let { toggleItemSelection(it) }
                if (selectedItems.isEmpty()) {
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
                    onLongSelectionChanged?.invoke(true)
                }
            } else {
                onItemClick(group.smallItem2)
            }
        }
        
        //stroke
        binding.apply {
            cardViewLarge.strokeColor = if (selectedItems.contains(group.largeItem)) {
                ContextCompat.getColor(context, R.color.tabTxtColor)
            } else {
                ContextCompat.getColor(context, R.color.stroke_color)
            }

            cardViewSmall1.strokeColor = if (selectedItems.contains(group.smallItem1)) {
                ContextCompat.getColor(context, R.color.tabTxtColor)
            } else {
                ContextCompat.getColor(context, R.color.stroke_color)
            }

            cardViewSmall2.strokeColor = if (selectedItems.contains(group.smallItem2)) {
                ContextCompat.getColor(context, R.color.tabTxtColor)
            } else {
                ContextCompat.getColor(context, R.color.stroke_color)
            }
        }
        //icon select
        binding.apply {
            if (isSelectionMode){
                isLarge1Selected.visibility = View.VISIBLE
                isSmall1Selected.visibility = View.VISIBLE
                isSmall2Selected.visibility = View.VISIBLE
            }else{
                isLarge1Selected.visibility = View.GONE
                isSmall1Selected.visibility = View.GONE
                isSmall2Selected.visibility = View.GONE
            }
            isLarge1Selected.isChecked = selectedItems.contains(group.largeItem)
            isSmall1Selected.isChecked = selectedItems.contains(group.smallItem1)
            isSmall2Selected.isChecked = selectedItems.contains(group.smallItem2)
        }

        //on Hold
        binding.apply {
            cardViewLarge.setOnLongClickListener {
                if (isSelectionMode) {
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
                    toggleSelectionMode(true)
                    group.largeItem?.let { toggleItemSelection(it) }
                    onLongSelectionChanged?.invoke(true)
                }
                true
            }

            cardViewSmall1.setOnLongClickListener {
                if (isSelectionMode) {
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
                    toggleSelectionMode(true)
                    group.smallItem1?.let { toggleItemSelection(it) }
                    onLongSelectionChanged?.invoke(true)
                }
                true
            }

            cardViewSmall2.setOnLongClickListener {
                if (isSelectionMode) {
                    toggleSelectionMode(false)
                    onLongSelectionChanged?.invoke(false)
                } else {
                    toggleSelectionMode(true)
                    group.smallItem2?.let { toggleItemSelection(it) }
                    onLongSelectionChanged?.invoke(true)
                }
                true
            }
        }


    }

    private fun rearrangeConstraint(binding: ItemSillySmileGroup2Binding, largeLeft: Boolean) {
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

    fun toggleItemSelection(item: T) {
        if (selectedItems.contains(item)) {
            selectedItems.remove(item)
        } else {
            selectedItems.add(item)
        }
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<T> = selectedItems.toList()

    fun toggleSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
        if (!enabled) selectedItems.clear()
        notifyDataSetChanged()
    }
}