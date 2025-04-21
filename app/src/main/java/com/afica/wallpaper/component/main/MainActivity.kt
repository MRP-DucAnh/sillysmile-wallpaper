package com.afica.wallpaper.component.main

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.adapter.MainPagerAdapter
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity

import com.afica.wallpaper.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    private lateinit var adapter: MainPagerAdapter
    companion object {
        fun startNewTask(activity : Activity) {
            val intent = Intent(activity, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            activity.startActivity(intent)
        }
    }

    override fun provideViewBinding(): ActivityMainBinding {
        return ActivityMainBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        super.initViews()



        viewBinding.viewPager.adapter = adapter

        // Kết nối ViewPager2 với TabLayout
        TabLayoutMediator(viewBinding.tabLayout, viewBinding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Wallpapers"
                1 -> "Video Wallpapers"
                2 -> "Favorites"
                3 -> "Saved Pictures"
                else -> "Tab ${position + 1}"
            }
        }.attach()

        setUpToolBarView()

    }


    private fun setUpToolBarView(){
        viewBinding.apply {
            toolBar.tvTitle.text = getString(R.string.app_name)
            //change text color ?
            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnRightImg.setImageResource(R.drawable.icon_settings)

            toolBar.tvTitle.setTextColor(resources.getColor(R.color.purple, theme))
            toolBar.btnRightImg.setImageTintList(ColorStateList.valueOf(resources.getColor(R.color.white, theme)))
        }

        //set Onclick
        viewBinding.apply {
            toolBar.btnLeft.setOnClickListener{
                onBackPressedDispatcher.onBackPressed()
            }
            toolBar.btnRight.setOnClickListener {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
            }
        }
    }

}

