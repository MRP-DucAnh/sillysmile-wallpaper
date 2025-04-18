package com.afica.wallpaper.component.main.ui.bottombarfragment.favorite

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.home.HomeViewModel
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.databinding.FragmentFavoriteBinding
import com.afica.wallpaper.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FavoriteFragment : BaseFragment<FragmentFavoriteBinding>() {

    private val viewModel: FavoriteViewModel by viewModels()
//    private lateinit var homeAdapter: HomeAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentFavoriteBinding {
        return FragmentFavoriteBinding.inflate(layoutInflater, container, false)
    }


    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()
    }

    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.favoritewallpaper)
        viewBinding.toolBar.btnRight.visibility = View.GONE
    }

    private fun setupRecyclerView() {}

}