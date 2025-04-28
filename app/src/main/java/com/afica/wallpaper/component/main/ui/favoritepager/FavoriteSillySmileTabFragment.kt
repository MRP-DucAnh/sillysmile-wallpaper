package com.afica.wallpaper.component.main.ui.favoritepager

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.databinding.FragmentFavoriteSillySmileTabBinding


class FavoriteSillySmileTabFragment : BaseFragment<FragmentFavoriteSillySmileTabBinding>() {


    override fun provideViewBinding(container: ViewGroup?): FragmentFavoriteSillySmileTabBinding {
        return FragmentFavoriteSillySmileTabBinding.inflate(layoutInflater, container, false)
    }


}