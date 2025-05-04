package com.afica.wallpaper.component.main.ui.seemoresilly

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity
import com.afica.wallpaper.component.main.ui.fragment.seemore4k.SeeMoreWallpaperAdapter
import com.afica.wallpaper.component.main.ui.seemoredouble.SeeMoreDoubleViewModel
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.showlivewallpaper.ShowLiveWallpaperActivity
import com.afica.wallpaper.component.main.ui.viewwallpaperactivity.ShowWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivitySeeMoreSillyBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class SeeMoreSillyActivity : BaseActivity<ActivitySeeMoreSillyBinding>() {

    private val viewModel: SeeMoreSillyViewModel by viewModels()

    private lateinit var wallpaperAdapter: SeeMoreSillyAdapter

    override fun provideViewBinding(): ActivitySeeMoreSillyBinding {
        return ActivitySeeMoreSillyBinding.inflate(layoutInflater)
    }
    override fun initViews() {
        super.initViews()
        setupRecyclerView()
        setUpToolBar()
    }

    override fun initData() {
        super.initData()
        viewModel.loadSillySmilesFromAssets(this)
    }

    override fun initObserver() {
        super.initObserver()

        viewModel.sillySmiles.observe(this) { sillySmiles ->
            wallpaperAdapter.setData(ArrayList(sillySmiles))
        }

        wallpaperAdapter.onClick = { wallpaper ->
            AppMemmory.currentVideoPath = wallpaper.path
            AppMemmory.currentLiveWallpaper = wallpaper
            startActivity(Intent(this, ShowLiveWallpaperActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        wallpaperAdapter = SeeMoreSillyAdapter(this)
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