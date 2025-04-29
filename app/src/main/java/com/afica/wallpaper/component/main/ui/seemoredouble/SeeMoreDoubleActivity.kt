package com.afica.wallpaper.component.main.ui.seemoredouble

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity
import com.afica.wallpaper.component.main.ui.fragment.seemore4k.SeeMoreWallpaperAdapter
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.showlivewallpaper.ShowLiveWallpaperViewModel
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivitySeeMoreDoubleBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class SeeMoreDoubleActivity : BaseActivity<ActivitySeeMoreDoubleBinding>() {

    private val viewModel: SeeMoreDoubleViewModel by viewModels()
    private lateinit var wallpaperAdapter: SeeMoreDoubleAdapter

    override fun provideViewBinding(): ActivitySeeMoreDoubleBinding {
        return ActivitySeeMoreDoubleBinding.inflate(layoutInflater)
    }


    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()
    }

    override fun initData() {
        super.initData()
        viewModel.loadDoubleWallpaperFromAssets(this)
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.doubleWallpapers.observe(this) { wallpaperList ->
            wallpaperAdapter.setData(ArrayList(wallpaperList))
        }

        wallpaperAdapter.onClick = { wallpaper ->
            AppMemmory.currentDoubleWallpaper = wallpaper

            startActivity(Intent(this, ViewDoubleWallpaperActivity::class.java))
        }
    }

    private fun setupRecyclerView() {


        wallpaperAdapter = SeeMoreDoubleAdapter(this)

        viewBinding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = wallpaperAdapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    val spacing = 16
                    outRect.left = spacing / 2
                    outRect.right = spacing / 2
                    outRect.bottom = spacing / 2
                }
            })
        }
    }

    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.doublewallpaper)
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.btnRightImg.visibility = View.GONE
        viewBinding.toolBar.btnRight.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        viewBinding.toolBar.btnLeft.setSafeOnClickListener {
            finish()
        }

    }
}