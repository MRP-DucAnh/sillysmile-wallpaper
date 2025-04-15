package com.afica.wallpaper.component.main.ui.showlivewallpaper

import android.app.WallpaperManager
import android.content.Intent
import android.content.res.ColorStateList

import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels

import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.showlivewallpaper.preview.LiveWallpaperPreviewActivity
import com.afica.wallpaper.data.database.AppMemmory
import com.afica.wallpaper.databinding.ActivityShowLiveWallpaperBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.wallpaperhelper.VideoLiveWallpaperService

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ShowLiveWallpaperActivity : BaseActivity<ActivityShowLiveWallpaperBinding>() {

    private val viewModel: ShowLiveWallpaperViewModel by viewModels()

    private val wallpaperLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                // Người dùng đã đặt hình nền thành công
                Toast.makeText(this, "Wallpaper set successfully!", Toast.LENGTH_SHORT).show()
            } else {
                // Người dùng không đặt hình nền hoặc có lỗi xảy ra
                Toast.makeText(this, "Failed to set wallpaper.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun provideViewBinding(): ActivityShowLiveWallpaperBinding {
        return ActivityShowLiveWallpaperBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        Log.d("SLW", "Video path: ${viewModel.videoPath.value} AppMem: ${AppMemmory.currentVideoPath}")
        super.initViews()
        setUpToolBarView()
        observeViewModel()

        viewBinding.btnSetAs.setOnClickListener {
            if (!viewModel.videoPath.value.isNullOrEmpty()) {
                VideoLiveWallpaperService.setToWallPaper(this, wallpaperLauncher)
//                viewModel.clearShareIntent()
            } else {
                Toast.makeText(this, this.getString(R.string.path_empty), Toast.LENGTH_SHORT).show()
//                viewModel.clearShareIntent()
            }
        }

        viewBinding.wallpaperframe.setSafeOnClickListener {
            startActivity(Intent(this@ShowLiveWallpaperActivity, LiveWallpaperPreviewActivity::class.java))

        }
    }

    private fun observeViewModel() {
        viewModel.videoPath.observe(this) { videoPath ->
            if (!videoPath.isNullOrEmpty()&& viewModel.player.value == null) {
                viewModel.initializePlayer(application)
            }
        }

        viewModel.player.observe(this) { player ->
            viewBinding.videoWallpaper.player = player
        }

        viewModel.shareIntent.observe(this) { intent ->
            intent?.let { startActivity(it)
                viewModel.clearShareIntent()
            }
        }
    }

    private fun setUpToolBarView() {
        viewBinding.apply {
            toolBar.tvTitle.text = getString(R.string.app_name)
            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnLeft.visibility = View.VISIBLE
            toolBar.btnRight.setImageResource(R.drawable.show_share_icon)
            toolBar.tvTitle.visibility = View.GONE
            toolBar.btnRight.setImageTintList(ColorStateList.valueOf(resources.getColor(R.color.white, theme)))


            toolBar.btnLeft.setOnClickListener { finish() }
            toolBar.btnRight.setSafeOnClickListener { viewModel.createShareIntent() }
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