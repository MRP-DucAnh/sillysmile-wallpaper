package com.afica.wallpaper.component.main.ui.historypager.sillysmiletab

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.databinding.FragmentHistorySillySmileTabBinding

class HistorySillySmileTabFragment : BaseFragment<FragmentHistorySillySmileTabBinding>() {
    override fun provideViewBinding(container: ViewGroup?): FragmentHistorySillySmileTabBinding {
        return FragmentHistorySillySmileTabBinding.inflate(layoutInflater, container, false)
    }

    companion object {
        fun newInstance() = HistorySillySmileTabFragment()
    }

    private val viewModel: HistorySillySmileTabViewModel by viewModels()


}