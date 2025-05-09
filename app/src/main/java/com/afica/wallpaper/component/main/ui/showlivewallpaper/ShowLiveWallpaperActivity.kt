package com.afica.wallpaper.component.main.ui.showlivewallpaper

import android.app.WallpaperManager
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri

import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2

import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity
import com.afica.wallpaper.component.main.ui.fragment.viewwallpaper.ShowPagerAdapter
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.showlivewallpaper.preview.LiveWallpaperPreviewActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.databinding.ActivityShowLiveWallpaperBinding
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.sharevideo.VideoUtils
import com.afica.wallpaper.utils.wallpaperhelper.VideoLiveWallpaperService

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ShowLiveWallpaperActivity : BaseActivity<ActivityShowLiveWallpaperBinding>() {

    private val viewModel: ShowLiveWallpaperViewModel by viewModels()

    private lateinit var showPagerAdapter: ShowLivePagerAdapter


    override fun provideViewBinding(): ActivityShowLiveWallpaperBinding {
        return ActivityShowLiveWallpaperBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        super.initViews()
        setUpToolBarView()
        BannerAdsUtils.initBannerAll(this, this, viewBinding.frAdsBanner)

        viewBinding.viewPager.apply {
            // Hiển thị các item bên cạnh
            clipToPadding = false
            clipChildren = false
            offscreenPageLimit = 3 // Giữ các item xung quanh trong bộ nhớ

            // Tạo khoảng cách giữa các item
            setPageTransformer(
                OffsetPageTransformer(
                    8
                )
            ) // Điều chỉnh khoảng cách
        }
        viewBinding.bottomBtn.setOnClickListener {
            AppMemmory.currentLiveWallpaper = showPagerAdapter.getCurrentItem(viewBinding.viewPager.currentItem)!!
            AppMemmory.currentVideoPath = showPagerAdapter.getCurrentItem(viewBinding.viewPager.currentItem)!!.path

            startActivity(Intent(this, AnimationSettingActivity::class.java))
        }
        updateLikeButtonView(AppMemmory.currentLiveWallpaper)

        viewBinding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val currentItem = showPagerAdapter.getCurrentItem(position)
                if (currentItem != null) {
                    AppMemmory.currentLiveWallpaper = currentItem
                }
                updateLikeButtonView(currentItem!!)
            }
        })

    }

    override fun initObserver() {
        super.initObserver()
        viewModel.sillySmiles.observe(this) { wallpaper ->
            showPagerAdapter = ShowLivePagerAdapter(this).apply {
                setData(ArrayList(wallpaper))
            }
            viewBinding.viewPager.adapter = showPagerAdapter
            val currentWallpaper = AppMemmory.currentLiveWallpaper
            val currentIndex = wallpaper.indexOfFirst { it.path == currentWallpaper?.path }

            // Nếu tìm thấy thì set vị trí, ngược lại giữ nguyên
            if (currentIndex != -1) {
                viewBinding.viewPager.setCurrentItem(currentIndex, false)
            }
        }

    }

    private fun setUpToolBarView() {
        viewBinding.apply {
            toolBar.tvTitle.text = getString(R.string.app_name)
            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnRight2.visibility = View.VISIBLE
            toolBar.btnLeft.visibility = View.VISIBLE
            toolBar.btnRightImg.setImageResource(R.drawable.ic_share)
            toolBar.btnRightImg2.setImageResource(R.drawable.ic_heart)
            toolBar.tvTitle.visibility = View.VISIBLE
            toolBar.tvTitle.text = getString(R.string.viewwallpaper)
            toolBar.btnRightImg.setImageTintList(ColorStateList.valueOf(resources.getColor(R.color.white, theme)))
            toolBar.btnLeft.setOnClickListener { finish() }
            toolBar.btnRight.setSafeOnClickListener { viewModel.createShareIntent() }
        }

        viewBinding.toolBar.btnRight2.setSafeOnClickListener {
            AppMemmory.currentLiveWallpaper.liked.let { it -> AppMemmory.currentLiveWallpaper.liked = !it }

            updateLikeButtonView(AppMemmory.currentLiveWallpaper,true )

        }

        viewBinding.toolBar.btnRight.setSafeOnClickListener {
            shareVideo()

        }
    }

    private fun shareVideo() {
        val currentVideoPath = AppMemmory.currentLiveWallpaper.path

        if (currentVideoPath.startsWith("file://") || currentVideoPath.startsWith("content://")) {
            // Trường hợp file hoặc Uri
            val uri = Uri.parse(currentVideoPath)
            VideoUtils.shareVideo(this, uri)
        } else {
            // Giả định là file trong assets (tên file)
            VideoUtils.shareAssetVideo(this, currentVideoPath)
        }
    }


    private fun updateLikeButtonView(wallpaper: LiveWallpaperModel, onLikeClicked: Boolean = false){
        val isLiked = wallpaper.liked
        if (isLiked){
            viewBinding.toolBar.btnRightImg2.setImageResource(R.drawable.ic_heart_1)
        }else{
            viewBinding.toolBar.btnRightImg2.setImageResource(R.drawable.ic_heart)
        }
        if (onLikeClicked){
            viewModel.toggleLike(wallpaper)
        }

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



    override fun onStop() {
        super.onStop()
        viewModel.player.value?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.releasePlayer()
    }

    override fun onResume() {
        super.onResume()

        viewModel.player.value?.playWhenReady = true  // Tiếp tục phát khi quay lại
    }



}