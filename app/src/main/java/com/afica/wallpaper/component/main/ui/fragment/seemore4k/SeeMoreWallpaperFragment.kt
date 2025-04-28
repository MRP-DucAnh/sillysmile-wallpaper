package com.afica.wallpaper.component.main.ui.fragment.seemore4k

import android.app.Dialog
import android.content.Intent
import android.content.res.Resources
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.home.DoubleWallpaperAdapter
import com.afica.wallpaper.component.main.ui.bottombarfragment.home.WallpaperAdapter
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperActivity
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperViewModel
import com.afica.wallpaper.component.main.ui.viewwallpaperactivity.ShowWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentSeeMoreWallpaperBinding
import com.afica.wallpaper.databinding.FragmentViewDoubleWallpaperBinding
import com.afica.wallpaper.utils.dpToPx
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.google.android.material.tabs.TabLayout
import kotlin.getValue


class SeeMoreWallpaperFragment : BaseFragment<FragmentSeeMoreWallpaperBinding>() {

    private val viewModel: SeeMoreWallpaperViewModel by viewModels()

    private var loadingDialog: Dialog? = null

    private lateinit var wallpaperAdapter: SeeMoreWallpaperAdapter

    override fun provideViewBinding(container: ViewGroup?): FragmentSeeMoreWallpaperBinding {
        return FragmentSeeMoreWallpaperBinding.inflate(layoutInflater, container, false)
    }

    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()
        setupTabLayoutFromStyles()
    }

    override fun initObserver() {
        super.initObserver()
        observeViewModel()


        wallpaperAdapter.onClick = { wallpaper ->
            AppMemmory.currentWallpaper = wallpaper
            AppMemmory.sourceWallpaper = "all"
            startActivity(Intent(requireContext(), ShowWallpaperActivity::class.java))
        }
    }

    override fun initData() {
        super.initData()
        viewModel.loadImagesFromAssets(requireContext())
    }


    private fun setupRecyclerView() {
        wallpaperAdapter = SeeMoreWallpaperAdapter(requireContext())
        val layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        layoutManager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_NONE

        viewBinding.recyclerView.apply {
            this.layoutManager = layoutManager
            adapter = wallpaperAdapter
            setHasFixedSize(true)
            itemAnimator = null

            viewTreeObserver.addOnGlobalLayoutListener {
                layoutManager.invalidateSpanAssignments()
            }
        }
    }


    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.discoverwallpapers)
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.btnRightImg.visibility = View.GONE
        viewBinding.toolBar.btnRight.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }
        viewBinding.toolBar.btnLeft.setSafeOnClickListener {
            findNavController().navigateUp()
        }

    }

    private fun observeViewModel() {
//        viewModel.wallpapers.observe(viewLifecycleOwner) { wallpaperList ->
//            wallpaperAdapter.setData(ArrayList(wallpaperList))
//        }

        viewModel.filteredWallpapers.observe(viewLifecycleOwner) { filteredList ->
            wallpaperAdapter.setData(ArrayList(filteredList.shuffled()))
        }

    }


    private fun setupTabLayoutFromStyles() {
        val tabLayout = viewBinding.tabLayout
        tabLayout.removeAllTabs()

        viewModel.availableStyles.observe(viewLifecycleOwner) { styles ->
            // Clear existing tabs to avoid duplicates
            tabLayout.removeAllTabs()

            // Add "All" tab first
            tabLayout.addTab(tabLayout.newTab().setText("All"))

            // Add tabs for each style
            styles.forEach { styleName ->
                tabLayout.addTab(tabLayout.newTab().setText(styleName))
            }

            tabLayout.post {
                val tabStrip = tabLayout.getChildAt(0) as ViewGroup
                for (i in 0 until tabStrip.childCount) {
                    val tabView = tabStrip.getChildAt(i) as ViewGroup
                    val layoutParams = tabView.layoutParams as ViewGroup.MarginLayoutParams
                    layoutParams.marginEnd = 12.dpToPx()
                    layoutParams.marginStart = if (i == 0) 12.dpToPx() else 0 // thêm margin trái cho tab đầu
                    tabView.layoutParams = layoutParams
                    tabView.requestLayout()
                }
            }

            // Select first tab by default to trigger initial data load
            tabLayout.getTabAt(0)?.select()
        }



        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val selectedTab = tab?.text?.toString()
                viewModel.filterWallpapersByStyle(if (selectedTab == "All") null else selectedTab)
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }


}