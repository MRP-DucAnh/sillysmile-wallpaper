package com.afica.wallpaper.component.main.ui.settings

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.databinding.ItemSettingsBinding

class SettingsAdapter(
    private  val context: Context
) :BaseAdapter<SettingsItem,ItemSettingsBinding>(){
    override fun provideViewBinding(parent: ViewGroup): ItemSettingsBinding {
        return ItemSettingsBinding.inflate(LayoutInflater.from(context),parent,false
        )
    }

    override fun binData(viewBinding: ItemSettingsBinding, item: SettingsItem) {
        viewBinding.imgSettingIcon.setImageResource(item.iconRes ?: 0)
        viewBinding.tvTitleSetting.text = context.getString(item.title)
        viewBinding.root.setOnClickListener {
            onClick?.invoke(item)
        }
    }
}