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
import com.afica.wallpaper.component.main.ui.favoritepager.ViewPagerAdapter
import com.afica.wallpaper.component.main.ui.bottombarfragment.home.HomeViewModel
import com.afica.wallpaper.component.main.ui.favoritepager.FavoriteDoubleTabFragment
import com.afica.wallpaper.component.main.ui.favoritepager.FavoriteSillySmileTabFragment
import com.afica.wallpaper.component.main.ui.favoritepager.FavoriteWallpaperTabFragment
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.databinding.FragmentFavoriteBinding
import com.afica.wallpaper.databinding.FragmentHomeBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.google.android.material.tabs.TabLayoutMediator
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

        setUpToolBar()

        val fragments = listOf(
            FavoriteSillySmileTabFragment() to getString(R.string.sillysmile),
            FavoriteWallpaperTabFragment() to getString(R.string.fkwallpaper),
            FavoriteDoubleTabFragment() to getString(R.string.doublee)
        )

        // Setup ViewPager2 adapter
        val adapter = ViewPagerAdapter(this, fragments)
        viewBinding.viewPagerId.adapter = adapter

        // Attach TabLayout with ViewPager2
        TabLayoutMediator(viewBinding.tabLayoutId, viewBinding.viewPagerId) { tab, position ->
            tab.text = fragments[position].second
        }.attach()
    }


    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.favoritewallpaper)
        viewBinding.toolBar.btnRight.visibility = View.GONE
        viewBinding.toolBar.btnRightImg.setImageResource(R.drawable.delete_ic)

        viewBinding.toolBar.btnRight.setSafeOnClickListener {
            val currentItem = viewBinding.viewPagerId.currentItem
            val fragmentTag = "f$currentItem"
            val childFragment = childFragmentManager.findFragmentByTag(fragmentTag)
            if (childFragment is OnDeleteRequested) {
                childFragment.onDeleteClicked()
            }
        }
    }

    fun onBtnRightClickListener(){

    }

    fun setVisibilityDeleteIcon(onHold: Boolean){
        if (onHold){
            viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        }else{
            viewBinding.toolBar.btnRight.visibility = View.GONE
        }
    }

}


interface OnDeleteRequested {
    fun onDeleteClicked()
}
