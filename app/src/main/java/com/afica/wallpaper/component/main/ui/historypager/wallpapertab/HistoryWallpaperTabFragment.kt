package com.afica.wallpaper.component.main.ui.historypager.wallpapertab

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.databinding.FragmentHistoryWallpaperTabBinding

class HistoryWallpaperTabFragment : BaseFragment<FragmentHistoryWallpaperTabBinding>() {
    override fun provideViewBinding(container: ViewGroup?): FragmentHistoryWallpaperTabBinding {
        return FragmentHistoryWallpaperTabBinding.inflate(layoutInflater, container, false)
    }

    companion object {
        fun newInstance() = HistoryWallpaperTabFragment()
    }

    private val viewModel: HistoryWallpaperTabViewModel by viewModels()


}