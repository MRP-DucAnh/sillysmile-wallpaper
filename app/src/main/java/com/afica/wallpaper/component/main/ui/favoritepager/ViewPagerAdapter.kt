package com.afica.wallpaper.component.main.ui.favoritepager

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(
    fragment: Fragment, // dùng Fragment thay vì FragmentActivity
    private val fragmentList: List<Pair<Fragment, String>>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = fragmentList.size

    override fun createFragment(position: Int): Fragment = fragmentList[position].first
}

