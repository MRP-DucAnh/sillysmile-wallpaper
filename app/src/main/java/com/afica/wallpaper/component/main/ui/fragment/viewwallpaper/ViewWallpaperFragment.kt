package com.afica.wallpaper.component.main.ui.fragment.viewwallpaper

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.main.ui.bottombarfragment.history.HistoryViewModel
import com.afica.wallpaper.component.main.ui.bottombarfragment.home.HomeViewModel
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentHistoryBinding
import com.afica.wallpaper.databinding.FragmentViewWallpaperBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class ViewWallpaperFragment : BaseFragment<FragmentViewWallpaperBinding>() {

    private val viewModel: HomeViewModel by activityViewModels()

    private lateinit var showPagerAdapter: ShowPagerAdapter
    override fun provideViewBinding(container: ViewGroup?): FragmentViewWallpaperBinding {
        return FragmentViewWallpaperBinding.inflate(layoutInflater, container, false)
    }
    override fun initViews() {
        super.initViews()
        viewBinding.viewPager.apply {
            // Hiển thị các item bên cạnh
            clipToPadding = false
            clipChildren = false
            offscreenPageLimit = 3 // Giữ các item xung quanh trong bộ nhớ

            // Tạo khoảng cách giữa các item
            setPageTransformer(OffsetPageTransformer(8)) // Điều chỉnh khoảng cách
        }

        setupRecyclerView()
        setUpToolBar()
    }

    // Class tạo hiệu ứng hiển thị item tiếp theo
    private class OffsetPageTransformer(private val offset: Int) : ViewPager2.PageTransformer {
        override fun transformPage(page: View, position: Float) {
            val offsetPx = offset * position
            page.translationX = -offsetPx
            page.scaleY = 1 - 0.15f * kotlin.math.abs(position) // Hiệu ứng thu nhỏ
//            page.scaleY =  1f * kotlin.math.abs(position)
        }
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

    override fun initObserver() {
        super.initObserver()
        viewModel.wallpapers.observe(this) { wallpaper ->
            showPagerAdapter = ShowPagerAdapter(requireContext()).apply {
                setData(ArrayList(wallpaper))
            }

            viewBinding.viewPager.adapter = showPagerAdapter
            viewBinding.viewPager.setCurrentItem(AppMemmory.currentWallpapersPos, false)
        }
    }


    private fun setupRecyclerView() {}
}