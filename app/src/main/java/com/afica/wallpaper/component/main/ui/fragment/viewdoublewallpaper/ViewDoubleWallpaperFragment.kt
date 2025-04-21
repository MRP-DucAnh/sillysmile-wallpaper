package com.afica.wallpaper.component.main.ui.fragment.viewdoublewallpaper

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.databinding.FragmentViewDoubleWallpaperBinding
import com.afica.wallpaper.databinding.FragmentViewWallpaperBinding


class ViewDoubleWallpaperFragment : BaseFragment<FragmentViewDoubleWallpaperBinding>() {



    override fun provideViewBinding(container: ViewGroup?): FragmentViewDoubleWallpaperBinding {
        return FragmentViewDoubleWallpaperBinding.inflate(layoutInflater, container, false)
    }

}