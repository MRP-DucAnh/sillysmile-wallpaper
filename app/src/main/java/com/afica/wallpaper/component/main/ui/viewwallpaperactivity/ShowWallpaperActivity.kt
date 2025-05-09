package com.afica.wallpaper.component.main.ui.viewwallpaperactivity

import android.app.WallpaperManager
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.afica.wallpaper.App

import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.fragment.viewwallpaper.ShowPagerAdapter
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.preview.WallpaperPreviewActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.databinding.ActivityShowWallpaperBinding
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.dialog.SuccessDialogFragment
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.shareimg.ImageUtils
import com.afica.wallpaper.utils.shareimg.ImageUtils.shareImage
import com.afica.wallpaper.utils.wallpaperhelper.WallpaperHelper
import com.bumptech.glide.Glide

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


@AndroidEntryPoint
class ShowWallpaperActivity : BaseActivity<ActivityShowWallpaperBinding>() {

    lateinit var dialog: SetAsBottomDialogFragment
    private val viewModel: WallpaperViewModel by viewModels()


    private lateinit var showPagerAdapter: ShowPagerAdapter

    override fun provideViewBinding(): ActivityShowWallpaperBinding {
        return ActivityShowWallpaperBinding.inflate(layoutInflater)
    }


    override fun initViews() {
        super.initViews()
        BannerAdsUtils.initBannerAll(this, this, viewBinding.frAdsBanner)

        viewBinding.viewPager.apply {
            // Hiển thị các item bên cạnh
            clipToPadding = false
            clipChildren = false
            offscreenPageLimit = 3 // Giữ các item xung quanh trong bộ nhớ

            // Tạo khoảng cách giữa các item
            setPageTransformer(OffsetPageTransformer(8)) // Điều chỉnh khoảng cách
        }


        viewBinding.setWallpaperButton.setSafeOnClickListener {
            dialog = SetAsBottomDialogFragment { option ->
                lifecycleScope.launch {
                    viewModel.setWallpaper(option)  // Gọi ViewModel từ đây
                }
            }
            dialog.show(supportFragmentManager, "tag")
        }


        viewBinding.previewButton.setSafeOnClickListener {
            goToPreview()
        }

        viewBinding.likeButton.setSafeOnClickListener {
            AppMemmory.currentWallpaper.liked.let { it -> AppMemmory.currentWallpaper.liked = !it }
            updateLikeButtonView(AppMemmory.currentWallpaper, true)
        }
        updateLikeButtonView(AppMemmory.currentWallpaper)

        viewBinding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val currentItem = showPagerAdapter.getCurrentItem(position)
                if (currentItem != null) {
                    AppMemmory.currentWallpaper = currentItem
                }
                updateLikeButtonView(currentItem!!)
            }
        })


        dialogSuccessListener()
        setUpToolBar()
    }

    override fun initData() {
        super.initData()
        when (AppMemmory.sourceWallpaper){
            "all" -> {
                viewModel.loadDataFromAssets(this)
            }
            "favorite" -> {
                viewModel.loadWallpapersFavorite(this)
            }
            "history" -> {
                viewModel.loadWallpapersHistory(this)
            }
        }
//        viewModel.loadDataFromAssets(this)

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

    private fun  setUpToolBar(){
        viewBinding.toolBar.tvTitle.text = getString(R.string.viewwallpaper)
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.btnLeft.setSafeOnClickListener {
            finishAndRemoveTask()
        }
        viewBinding.toolBar.btnRight.setOnClickListener {
            shareAssetImg()
        }

        viewBinding.toolBar.btnRightImg.setImageResource(R.drawable.ic_share)
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.wallpapers.observe(this) { wallpaper ->
            showPagerAdapter = ShowPagerAdapter(this@ShowWallpaperActivity).apply {
                setData(ArrayList(wallpaper))
            }

            viewBinding.viewPager.adapter = showPagerAdapter

            val currentWallpaper = AppMemmory.currentWallpaper
            val currentIndex = wallpaper.indexOfFirst { it.path == currentWallpaper?.path }

            // Nếu tìm thấy thì set vị trí, ngược lại giữ nguyên
            if (currentIndex != -1) {
                viewBinding.viewPager.setCurrentItem(currentIndex, false)
            }

        }

        lifecycleScope.launch {
            viewModel.setWallpaperEvent.collect { type ->
                applyWallpaper(type)
            }
        }
    }


    private suspend fun loadBitmap(imagePath: String): Bitmap? {
        Log.d("ViewWallPaperFragment", "loadBitmap: $imagePath")
        return withContext(Dispatchers.IO) {
            ImageUtils.downloadBitmap(this@ShowWallpaperActivity, imagePath)
        }
    }

    private fun applyWallpaper(type: Int) {
        val currentPosition = viewBinding.viewPager.currentItem
        val imagePath = showPagerAdapter.getItemPath(currentPosition)
        AppMemmory.currentWallpapersPos = currentPosition
        if (!imagePath.isNullOrEmpty()) {
            lifecycleScope.launch {
                val bitmap = loadBitmap(imagePath)
                if (bitmap != null) {
                    WallpaperHelper.applyWallpaper(this@ShowWallpaperActivity, bitmap, type,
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
                        this@ShowWallpaperActivity,
                        "Failed to load image",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            Toast.makeText(this@ShowWallpaperActivity, "No image selected", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dialogSuccessListener(){
        //lắng nghe sự kiện người dùng nhấn quay về home
        supportFragmentManager.setFragmentResultListener("success_dialog_result",  this) { _, result ->
            when {
                result.getBoolean("go_home", false) -> {
                    HomeActivity.startNewTask(this@ShowWallpaperActivity)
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
    private fun showDialogSuccess() {
        val dialog = SuccessDialogFragment.newInstance(getString(R.string.applysuccess))
        dialog.show(supportFragmentManager, "SuccessDialog")
    }


    //truyền đường dẫn trực tiếp file ảnh trong gallery
    private fun goToPreview(){
        val intent = Intent(this, WallpaperPreviewActivity::class.java)
        startActivity(intent)

    }

    private fun shareAssetImg() {
        val wallpaper = AppMemmory.currentWallpaper
        if (wallpaper == null) {
            Toast.makeText(this, "Wallpaper not found", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val bitmap = ImageUtils.downloadBitmap(this@ShowWallpaperActivity, wallpaper.path)
            if (bitmap != null) {
                ImageUtils.shareImage(this@ShowWallpaperActivity, bitmap)
            } else {
                Toast.makeText(this@ShowWallpaperActivity, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateLikeButtonView(wallpaper: WallpaperModel, onLikeClicked: Boolean = false){
        val isLiked = wallpaper.liked
        if (isLiked){
            viewBinding.likeButton.setBackgroundResource(R.drawable.bg_pink_btn)
        }else{
            viewBinding.likeButton.setBackgroundResource(R.drawable.bg_dark_btn)
        }
        if (onLikeClicked){
            viewModel.toggleLike(wallpaper)
        }
    }
}


