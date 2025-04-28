package com.afica.wallpaper.component.main.ui.bottombarfragment.history

import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.favoritepager.ViewPagerAdapter
import com.afica.wallpaper.component.main.ui.historypager.doubletab.HistoryDoubleTabFragment
import com.afica.wallpaper.component.main.ui.historypager.sillysmiletab.HistorySillySmileTabFragment
import com.afica.wallpaper.component.main.ui.historypager.wallpapertab.HistoryWallpaperTabFragment
import com.afica.wallpaper.databinding.FragmentHistoryBinding
import com.google.android.material.tabs.TabLayoutMediator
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
        setUpViewPager()
    }

    private fun setUpToolBar() {
        viewBinding.toolBar.tvTitle.text = getString(R.string.discoverwallpapers)
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.btnRightImg.setImageResource(R.drawable.delete_ic)
        viewBinding.toolBar.btnRight.setOnClickListener {

        }


    }

    private fun setUpViewPager() {
        val fragments = listOf(
            HistorySillySmileTabFragment() to getString(R.string.sillysmile),
            HistoryWallpaperTabFragment() to getString(R.string.fkwallpaper),
            HistoryDoubleTabFragment() to getString(R.string.doublee)
        )

        // Setup ViewPager2 adapter
        val adapter = ViewPagerAdapter(requireActivity(), fragments)
        viewBinding.viewPagerId.adapter = adapter

        // Attach TabLayout with ViewPager2
        TabLayoutMediator(viewBinding.tabLayoutId, viewBinding.viewPagerId) { tab, position ->
            tab.text = fragments[position].second
        }.attach()
    }

    private fun setupRecyclerView() {}
}