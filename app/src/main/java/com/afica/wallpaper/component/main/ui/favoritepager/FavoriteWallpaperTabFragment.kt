package com.afica.wallpaper.component.main.ui.favoritepager

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.favorite.FavoriteViewModel
import com.afica.wallpaper.databinding.FragmentFavoriteWallpaperTabBinding
import kotlin.getValue


class FavoriteWallpaperTabFragment: BaseFragment<FragmentFavoriteWallpaperTabBinding>() {


    override fun provideViewBinding(container: ViewGroup?): FragmentFavoriteWallpaperTabBinding {
        return FragmentFavoriteWallpaperTabBinding.inflate(layoutInflater, container, false)
    }

}