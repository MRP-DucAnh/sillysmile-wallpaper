package com.afica.wallpaper.component.language

import android.view.LayoutInflater
import android.view.ViewGroup
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.databinding.ItemLanguageBinding
import com.afica.wallpaper.domain.layer.LanguageModel
import com.afica.wallpaper.R

class LanguageAdapter : BaseAdapter<LanguageModel, ItemLanguageBinding>() {

    override fun provideViewBinding(parent: ViewGroup): ItemLanguageBinding {
        return ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemLanguageBinding, item: LanguageModel) {
        viewBinding.imgLanguage.setImageResource(item.iconRes)
        viewBinding.tvTitleLanguage.setText(item.nameRes)
        viewBinding.swLanguage.isChecked = item.selected

        // Set background theo trạng thái selected
        val backgroundRes = if (item.selected) {
            R.drawable.background_item_selected
        } else {
            R.drawable.background_item_language
        }
        viewBinding.container.setBackgroundResource(backgroundRes)

        viewBinding.root.setOnClickListener {
            onClick?.invoke(item)
        }
    }

    fun selectLanguage(languageCode: String) {
        var index = dataSet.indexOfFirst { it.selected }
        if (index > -1) {
            dataSet[index].selected = false
            notifyItemChanged(index)
        }
        index = dataSet.indexOfFirst { it.languageCode == languageCode }
        if (index > -1) {
            dataSet[index].selected = true
            notifyItemChanged(index)
        }
    }

    fun selectedLanguage(): LanguageModel? = dataSet.firstOrNull { it.selected }
}
