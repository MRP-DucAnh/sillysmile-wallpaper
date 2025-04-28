package com.afica.wallpaper.component.main.ui.favoritepager

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.fragment.seemore4k.SeeMoreWallpaperViewModel
import com.afica.wallpaper.databinding.FragmentFavoriteDoubleTabBinding
import kotlin.getValue


class FavoriteDoubleTabFragment : BaseFragment<FragmentFavoriteDoubleTabBinding>() {

    private val viewModel: SeeMoreWallpaperViewModel by viewModels()

    override fun provideViewBinding(container: ViewGroup?): FragmentFavoriteDoubleTabBinding {
        return FragmentFavoriteDoubleTabBinding.inflate(layoutInflater, container, false)
    }


}