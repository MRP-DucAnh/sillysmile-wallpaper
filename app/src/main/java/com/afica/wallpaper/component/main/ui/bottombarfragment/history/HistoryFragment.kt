package com.afica.wallpaper.component.main.ui.bottombarfragment.history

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
import com.afica.wallpaper.databinding.FragmentHistoryBinding
import com.afica.wallpaper.databinding.FragmentHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HistoryFragment : BaseFragment<FragmentHistoryBinding>() {

    private val viewModel: HistoryViewModel by viewModels()
//    private lateinit var homeAdapter: HomeAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentHistoryBinding {
        return FragmentHistoryBinding.inflate(layoutInflater, container, false)
    }
    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()
    }

    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.discoverwallpapers)
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.btnRightImg.setImageResource(R.drawable.delete_ic)
        viewBinding.toolBar.btnRight.setOnClickListener {

        }


    }

    private fun setupRecyclerView() {}
}