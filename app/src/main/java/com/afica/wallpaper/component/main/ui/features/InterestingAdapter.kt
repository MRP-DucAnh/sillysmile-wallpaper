package com.afica.wallpaper.component.main.ui.features

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup

import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.databinding.ItemInterestingBinding

class InterestingAdapter(
    private  val context: Context
) : BaseAdapter<InterestingFeature, ItemInterestingBinding>() {
    override fun provideViewBinding(parent: ViewGroup): ItemInterestingBinding {
        return ItemInterestingBinding.inflate(LayoutInflater.from(context),parent,false
        )
    }

    override fun binData(viewBinding: ItemInterestingBinding, item: InterestingFeature) {

        viewBinding.tvTitle.text = context.getString(item.title)
        viewBinding.tvDes.text = context.getString(item.des)

        viewBinding.switchBtn.isChecked = item.hasChosen

        viewBinding.switchBtn.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                onClick?.invoke(item)
            }else{
                onClick?.invoke(item)
            }
        }



    }

}