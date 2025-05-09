package com.afica.wallpaper.component.main.ui.preview

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.afica.wallpaper.App
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.viewwallpaperactivity.SetAsBottomDialogFragment
import com.afica.wallpaper.component.main.ui.viewwallpaperactivity.WallpaperViewModel
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivityWallpaperPreviewBinding
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.dialog.SuccessDialogFragment
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.shareimg.ImageUtils
import com.afica.wallpaper.utils.wallpaperhelper.WallpaperHelper
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class WallpaperPreviewActivity : BaseActivity<ActivityWallpaperPreviewBinding>() {

    lateinit var dialog: SetAsBottomDialogFragment
    private val viewModel: PreviewWallpaperViewModel by viewModels()


    override fun provideViewBinding(): ActivityWallpaperPreviewBinding {
        return ActivityWallpaperPreviewBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        super.initViews()
        BannerAdsUtils.initBannerAll(this, this, viewBinding.frAdsBanner)

        loadImageFromAssets(AppMemmory.currentWallpaper.path,viewBinding.previewImg)

        setUpToolBarView()
        dialogSuccessListener()
    }

    private fun loadImageFromAssets(assetPath: String, imageView: ImageView) {
        Glide.with(imageView.context)
            .load(assetPath)
            .placeholder(R.drawable.loading)
            .error(R.drawable.loading)
            .into(imageView)
    }

    override fun initObserver() {
        super.initObserver()
        lifecycleScope.launch {
            viewModel.setWallpaperEvent.collect { type ->
                applyWallpaper(type)
            }
        }
    }

    private fun setUpToolBarView() {
        viewBinding.apply {
            toolBar.tvTitle.visibility = View.GONE
            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnLeft.visibility = View.VISIBLE
            toolBar.btnRightImg.setBackgroundResource(R.drawable.export_btn)
            toolBar.btnRightImg.setImageResource(0)
        }


        viewBinding.toolBar.btnLeft.setSafeOnClickListener {
            finish()
        }
        // Xử lý click vào nút Settings
        viewBinding.toolBar.btnRight.setOnClickListener {
            dialog = SetAsBottomDialogFragment { option ->
                lifecycleScope.launch {
                    viewModel.setWallpaper(option)  // Gọi ViewModel từ đây
                }
            }
            dialog.show(supportFragmentManager, "tag")
        }
    }

    private fun applyWallpaper(type: Int) {

        val imagePath = AppMemmory.currentWallpaper.path

        if (!imagePath.isNullOrEmpty()) {
            lifecycleScope.launch {
                val bitmap = loadBitmap(imagePath)
                if (bitmap != null) {
                    WallpaperHelper.applyWallpaper(this@WallpaperPreviewActivity, bitmap, type,
                        object : WallpaperHelper.WallpaperCallback {
                            override fun onSuccess() {
                                showDialogSuccess()
                                viewModel.updateWallpapers(listOf(AppMemmory.currentWallpaper))
                            }

                            override fun onFailure(e: Exception?) {

                            }
                        }


                    )
                } else {
                    Toast.makeText(
                        this@WallpaperPreviewActivity,
                        "Failed to load image",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            Toast.makeText(this@WallpaperPreviewActivity, "No image selected", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun loadBitmap(imagePath: String): Bitmap? {
        Log.d("ViewWallPaperFragment", "loadBitmap: $imagePath")
        return withContext(Dispatchers.IO) {
            ImageUtils.downloadBitmap(this@WallpaperPreviewActivity, imagePath)
        }
    }

    private fun showDialogSuccess() {
        val dialog = SuccessDialogFragment.newInstance(getString(R.string.applysuccess))
        dialog.show(supportFragmentManager, "SuccessDialog")
    }

    private fun dialogSuccessListener(){
        //lắng nghe sự kiện người dùng nhấn quay về home
        supportFragmentManager.setFragmentResultListener("success_dialog_result",  this) { _, result ->
            when {
                result.getBoolean("go_home", false) -> {
                    HomeActivity.startNewTask(this@WallpaperPreviewActivity)
                }

                result.getBoolean("is_share", false) -> {
                    shareApp()
                }
            }
        }

    }

    private fun shareApp(){
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out this awesome wallpaper app: https://play.google.com/store/apps/details?id=${packageName}"
                )
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_app)))
        } catch (e: Exception) {
            Log.e("ViewDoubleWallpaperActivity", "Failed to share app", e)

        }
    }

}