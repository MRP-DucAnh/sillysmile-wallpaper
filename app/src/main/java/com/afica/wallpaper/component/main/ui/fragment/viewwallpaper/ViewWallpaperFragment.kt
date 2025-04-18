package com.afica.wallpaper.component.main.ui.fragment.viewwallpaper

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.history.HistoryViewModel
import com.afica.wallpaper.databinding.FragmentHistoryBinding
import com.afica.wallpaper.databinding.FragmentViewWallpaperBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import kotlin.getValue


class ViewWallpaperFragment : BaseFragment<FragmentViewWallpaperBinding>() {

//    private val viewModel: HistoryViewModel by viewModels()
//    private lateinit var homeAdapter: HomeAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentViewWallpaperBinding {
        return FragmentViewWallpaperBinding.inflate(layoutInflater, container, false)
    }
    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()
    }

    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.discoverwallpapers)
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.btnLeft.setSafeOnClickListener {
            findNavController().navigateUp()
        }
        viewBinding.toolBar.btnRight.setOnClickListener {

        }


    }

    private fun setupRecyclerView() {}
}