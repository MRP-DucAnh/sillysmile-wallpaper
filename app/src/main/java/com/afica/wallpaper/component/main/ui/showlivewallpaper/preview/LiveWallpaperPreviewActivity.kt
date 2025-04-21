package com.afica.wallpaper.component.main.ui.showlivewallpaper.preview



import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.showwallpaper.WallpaperViewModel.Companion.BOTH
import com.afica.wallpaper.component.main.ui.showwallpaper.WallpaperViewModel.Companion.HOME_SCREEN
import com.afica.wallpaper.component.main.ui.showwallpaper.WallpaperViewModel.Companion.LOCK_SCREEN
import com.afica.wallpaper.databinding.ActivityLiveWallpaperPreviewBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LiveWallpaperPreviewActivity : BaseActivity<ActivityLiveWallpaperPreviewBinding>() {

    lateinit var dialog: SetAsBottomDialogFragment2
    private val viewModel: LiveWallpaperPreviewViewModel by viewModels()


    override fun provideViewBinding(): ActivityLiveWallpaperPreviewBinding {
        return ActivityLiveWallpaperPreviewBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        super.initViews()
        // Initialize the ActivityResultLauncher for wallpaper change

        setUpToolBarView()
        observeViewModel()

        // Load and initialize player for preview
        viewModel.initializePlayer(application)

        // Handle Set As button click to set wallpaper
        viewBinding.btnSetAs.setSafeOnClickListener {
            if (viewModel.videoPath.value.isNullOrEmpty()) {
                Toast.makeText(this, "No video path available", Toast.LENGTH_SHORT).show()
            } else {
                // Trigger live wallpaper preview or set wallpaper here
                Toast.makeText(this, "Wallpaper preview set", Toast.LENGTH_SHORT).show()
            }
        }

        viewBinding.btnSetAs.setOnClickListener {
            dialog = SetAsBottomDialogFragment2()
            dialog.show(supportFragmentManager, "tag")
        }


    }

    private fun observeViewModel() {
        viewModel.player.observe(this) { player ->
            viewBinding.videoWallpaper.player = player
        }

        lifecycleScope.launch {
            viewModel.setWallpaperEvent.collect{
                type ->
                applyWallpaper(type)
            }
        }
    }


    private fun setUpToolBarView() {
        viewBinding.toolBar.tvTitle.text = getString(R.string.app_name)
        viewBinding.toolBar.btnRightImg.setImageResource(R.drawable.show_share_icon)
        viewBinding.toolBar.tvTitle.visibility = View.GONE
        viewBinding.toolBar.btnLeft.setOnClickListener { finish() }
        viewBinding.btnSetAs.visibility = View.GONE
    }


    override fun onDestroy() {
        super.onDestroy()
        viewModel.releasePlayer()
    }

    private fun applyWallpaper(flag: Int) {

    }




}
