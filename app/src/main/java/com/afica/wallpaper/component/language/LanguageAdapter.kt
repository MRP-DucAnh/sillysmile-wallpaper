package com.afica.wallpaper.component.language

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.databinding.ItemLanguageBinding
import com.afica.wallpaper.domain.layer.LanguageModel

class LanguageAdapter : BaseAdapter<LanguageModel, ItemLanguageBinding>() {
    override fun provideViewBinding(parent: ViewGroup): ItemLanguageBinding {
        return ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemLanguageBinding, item: LanguageModel) {
        viewBinding.imgLanguage.setImageResource(item.iconRes)
        viewBinding.tvTitleLanguage.setText(item.nameRes)
        viewBinding.swLanguage.isChecked = item.selected
        viewBinding.root.setOnClickListener {
            onClick?.invoke(item)
        }
//        if (dataSet.indexOf(item) == 0) {
//            viewBinding.line.visibility = View.INVISIBLE
//        } else {
//            viewBinding.line.visibility = View.VISIBLE
//        }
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