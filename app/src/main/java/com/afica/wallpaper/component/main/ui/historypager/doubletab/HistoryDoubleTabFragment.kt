package com.afica.wallpaper.component.main.ui.historypager.doubletab

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.databinding.FragmentHistoryDoubleTabBinding

class HistoryDoubleTabFragment : BaseFragment<FragmentHistoryDoubleTabBinding>() {

    override fun provideViewBinding(container: ViewGroup?): FragmentHistoryDoubleTabBinding {
        return FragmentHistoryDoubleTabBinding.inflate(layoutInflater, container, false)
    }

    companion object {
        fun newInstance() = HistoryDoubleTabFragment()
    }

    private val viewModel: HistoryDoubleTabViewModel by viewModels()


}