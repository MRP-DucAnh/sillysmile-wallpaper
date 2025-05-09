package com.afica.wallpaper.component.main.ui.viewdoblewallpaper

import android.app.Dialog
import android.app.WallpaperManager
import android.content.Context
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
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.language.LanguageActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.preview.DoubleWallpaperPreviewActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.local.entities.DoubleWallpaperEntity
import com.afica.wallpaper.databinding.ActivityVideoPreviewBinding
import com.afica.wallpaper.databinding.ActivityViewDoubleWallpaperBinding
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.dialog.DialogManager
import com.afica.wallpaper.utils.dialog.SuccessDialogFragment

import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.observeAndApply
import com.afica.wallpaper.utils.shareimg.ImageUtils
import com.afica.wallpaper.utils.wallpaperhelper.WallpaperHelper
import com.bumptech.glide.Glide
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.getValue

@AndroidEntryPoint
class ViewDoubleWallpaperActivity : BaseActivity<ActivityViewDoubleWallpaperBinding>() {

    private val viewModel: ViewDoubleWallpaperViewModel by viewModels()

    private var loadingDialog: Dialog? = null


    override fun provideViewBinding(): ActivityViewDoubleWallpaperBinding {
        return ActivityViewDoubleWallpaperBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        super.initViews()
        BannerAdsUtils.initBannerAll(this, this, viewBinding.frAdsBanner)
        val currentDoubleWallpaper = AppMemmory.currentDoubleWallpaper
        viewBinding.apply {
            loadImageFromAssets(currentDoubleWallpaper.lockScreenPath, lockscreenImg)
            loadImageFromAssets(currentDoubleWallpaper.homeScreenPath, homescreenImg)

        }

        viewBinding.setWallpaperButton.setSafeOnClickListener {
            val isSetHomeScreen = viewModel.isSetHomeScreenLiveData.value
            val isSetLockScreen = viewModel.isSetLockScreenLiveData.value
            if (isSetLockScreen == true) {
                applyWallpaper(WallpaperManager.FLAG_LOCK, currentDoubleWallpaper.lockScreenPath) {

                }
            }
            if (isSetHomeScreen == true) {
                applyWallpaper(
                    WallpaperManager.FLAG_SYSTEM,
                    currentDoubleWallpaper.homeScreenPath
                ) {

                }
            }

            viewModel.updateDoubleWallpapers(listOf(currentDoubleWallpaper))

        }

        viewBinding.likeButton.setSafeOnClickListener {
            AppMemmory.currentDoubleWallpaper.liked.let { it -> AppMemmory.currentDoubleWallpaper.liked = !it }
            updateLikeButtonView(AppMemmory.currentDoubleWallpaper)
        }

        viewBinding.previewButton.setSafeOnClickListener {
            val intent = Intent(this, DoubleWallpaperPreviewActivity::class.java)
            startActivity(intent)
        }
        dialogSuccessListener()
        updateLikeButtonView(AppMemmory.currentDoubleWallpaper)
        setUpToolBar()
    }

    override fun initObserver() {
        super.initObserver()
        setupWallpaperOptionStates()

        viewModel.wallpaperApplyStatus.observeAndApply(this) { status ->
            val (lockSuccess, homeSuccess) = status
            val setLock = viewModel.isSetLockScreenLiveData.value == true
            val setHome = viewModel.isSetHomeScreenLiveData.value == true

            val shouldShowSuccessDialog =
                if (setLock && !setHome) (setLock && lockSuccess)
                else if (!setLock && setHome) (setHome && homeSuccess)
                else
                    (setLock && lockSuccess) && (setHome && homeSuccess)

            if (shouldShowSuccessDialog) {
                hideLoading1()

                showDialogSuccess()
                // Reset trạng thái sau khi hiển thị dialog để tránh hiển thị lại nếu LiveData cập nhật lại
                viewModel.updateWallpaperStatus(false, false)
            }
        }

    }

    private fun setUpToolBar() {
        viewBinding.apply {
            toolBar.btnLeft.setSafeOnClickListener {
                finishAndRemoveTask()
            }

            toolBar.tvTitle.text = getString(R.string.viewdoublewallpaper)

            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnRightImg.setImageResource(R.drawable.ic_share)
            toolBar.btnRight.setSafeOnClickListener {
                shareDoubleWallpaper(this@ViewDoubleWallpaperActivity)
            }
        }

    }

    private fun setupWallpaperOptionStates() {
        viewModel.isSetLockScreenLiveData.observe(this) { isSelected ->
            val strokeColor =
                if (isSelected) R.color.stroke_color_pink else R.color.stroke_color_unselected
            val tintColor = if (isSelected) R.color.text_pink_color else R.color.text_color

            viewBinding.cardLockScreen.strokeColor =
                ContextCompat.getColor(this@ViewDoubleWallpaperActivity, strokeColor)
            viewBinding.iconLockscreen.setColorFilter(
                ContextCompat.getColor(
                    this@ViewDoubleWallpaperActivity,
                    tintColor
                )
            )
            viewBinding.tvLockscreen.setTextColor(
                ContextCompat.getColor(
                    this@ViewDoubleWallpaperActivity,
                    tintColor
                )
            )

            viewBinding.cardLockscreen2.apply {
                strokeWidth =
                    if (isSelected) resources.getDimensionPixelSize(R.dimen.card_stroke_width) else 0
            }
            viewBinding.cardLockscreen2.strokeColor = if (isSelected) ContextCompat.getColor(
                this@ViewDoubleWallpaperActivity,
                R.color.stroke_color_pink
            ) else null ?: R.color.stroke_color_pink
        }

        viewModel.isSetHomeScreenLiveData.observe(this) { isSelected ->
            val strokeColor =
                if (isSelected) R.color.stroke_color_pink else R.color.stroke_color_unselected
            val tintColor = if (isSelected) R.color.text_pink_color else R.color.text_color

            viewBinding.cardHomeScreen.strokeColor =
                ContextCompat.getColor(this@ViewDoubleWallpaperActivity, strokeColor)
            viewBinding.iconHomeScreen.setColorFilter(
                ContextCompat.getColor(
                    this@ViewDoubleWallpaperActivity,
                    tintColor
                )
            )
            viewBinding.tvHomeScreen.setTextColor(
                ContextCompat.getColor(
                    this@ViewDoubleWallpaperActivity,
                    tintColor
                )
            )


            viewBinding.cardHomeScreen2.apply {
                strokeWidth =
                    if (isSelected) resources.getDimensionPixelSize(R.dimen.card_stroke_width) else 0
            }
            viewBinding.cardHomeScreen2.strokeColor = if (isSelected) ContextCompat.getColor(
                this@ViewDoubleWallpaperActivity,
                R.color.stroke_color_pink
            ) else null ?: R.color.stroke_color_pink
        }

        viewBinding.optionLockScreen.setOnClickListener {
            viewModel.toggleLockScreen()
        }

        viewBinding.optionHomeScreen.setOnClickListener {
            viewModel.toggleHomeScreen()
        }
    }


    private fun loadImageFromAssets(assetPath: String, imageView: ImageView) {
        Glide.with(imageView.context)
            .load(assetPath)
            .placeholder(R.drawable.loading)
            .error(R.drawable.loading)
            .into(imageView)
    }

    private fun shareDoubleWallpaper(context: Context) {
        val doubleWallpaper = AppMemmory.currentDoubleWallpaper
        val firstPath = doubleWallpaper.lockScreenPath
        val secondPath = doubleWallpaper.homeScreenPath

        lifecycleScope.launch {
            val bitmap1 = ImageUtils.downloadBitmap(context, firstPath)
            val bitmap2 = ImageUtils.downloadBitmap(context, secondPath)

            if (bitmap1 != null && bitmap2 != null) {
                ImageUtils.shareMultipleImages(context, listOf(bitmap1, bitmap2))
            } else {
                Toast.makeText(context, "Failed to load one or both images", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun dialogSuccessListener(){
        //lắng nghe sự kiện người dùng nhấn quay về home
        supportFragmentManager.setFragmentResultListener("success_dialog_result", this) { _, result ->
            when {
                result.getBoolean("go_home", false) -> {
                    HomeActivity.startNewTask(this)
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
                    "Check out this awesome wallpaper app: https://play.google.com/store/apps/details?id=$packageName"
                )
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_app)))
        } catch (e: Exception) {
            Log.e("ViewDoubleWallpaperActivity", "Failed to share app", e)
            Toast.makeText(this, "Cannot share app", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDialogSuccess() {
        val dialog = SuccessDialogFragment.newInstance(getString(R.string.applysuccess))

        dialog.show(supportFragmentManager, "SuccessDialog")
    }


    private fun applyWallpaper(
        type: Int,
        imagePath: String,
        applySuccess: (Boolean) -> Unit
    ) {
        showLoading1()
        if (imagePath.isNotEmpty()) {
            lifecycleScope.launch(Dispatchers.IO) {
                val bitmap = loadBitmap(imagePath)
                if (bitmap != null) {
                    WallpaperHelper.applyWallpaper(
                        this@ViewDoubleWallpaperActivity, bitmap, type,
                        object : WallpaperHelper.WallpaperCallback {
                            override fun onSuccess() {
                                if (type == WallpaperManager.FLAG_LOCK) {
//                                    showToast(getString(R.string.set_lock_wallpaper_success))
                                    viewModel.updateWallpaperStatus(
                                        lockSuccess = true,
                                        homeSuccess = viewModel.wallpaperApplyStatus.value?.second == true
                                    )
                                } else {
//                                    showToast(getString(R.string.set_home_wallpaper_success))
                                    viewModel.updateWallpaperStatus(
                                        lockSuccess = viewModel.wallpaperApplyStatus.value?.first == true,
                                        homeSuccess = true
                                    )
                                }
                                applySuccess.invoke(true)
                            }

                            override fun onFailure(e: Exception?) {
                                hideLoading1()
                                if (type == WallpaperManager.FLAG_LOCK) {
                                    showToast(getString(R.string.set_lock_wallpaper_failed))
                                    viewModel.updateWallpaperStatus(
                                        lockSuccess = false,
                                        homeSuccess = viewModel.wallpaperApplyStatus.value?.second == true
                                    )
                                } else {
                                    showToast(getString(R.string.set_home_wallpaper_failed))
                                    viewModel.updateWallpaperStatus(
                                        lockSuccess = viewModel.wallpaperApplyStatus.value?.first == true,
                                        homeSuccess = false
                                    )
                                }
                            }
                        }
                    )
                } else {
                    hideLoading1()
                    Toast.makeText(
                        this@ViewDoubleWallpaperActivity,
                        "Failed to load image",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun updateLikeButtonView(doubleWallpapers: DoubleWallpaperModel){
        val isLiked = doubleWallpapers.liked
        if (isLiked){
            viewBinding.likeButton.setBackgroundResource(R.drawable.bg_pink_btn)
        }else{
            viewBinding.likeButton.setBackgroundResource(R.drawable.bg_dark_btn)
        }
        viewModel.toggleLike(doubleWallpapers)
    }

    private suspend fun loadBitmap(imagePath: String): Bitmap? {
        Log.d("ViewWallPaperFragment", "loadBitmap: $imagePath")
        return withContext(Dispatchers.IO) {
            ImageUtils.downloadBitmap(this@ViewDoubleWallpaperActivity, imagePath)
        }
    }


    private fun showLoading1() {
        if (loadingDialog?.isShowing == true) return
        loadingDialog =
            DialogManager.loadingDialog(this@ViewDoubleWallpaperActivity, delayMillis = 5000)
    }

    private fun hideLoading1() {
        loadingDialog?.dismiss()
        loadingDialog = null
    }
}