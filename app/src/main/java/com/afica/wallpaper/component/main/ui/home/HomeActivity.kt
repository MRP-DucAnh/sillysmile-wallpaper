package com.afica.wallpaper.component.main.ui.home

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.View
import android.widget.PopupMenu
import androidx.navigation.fragment.NavHostFragment
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.showlivewallpaper.ShowLiveWallpaperActivity
import com.afica.wallpaper.component.main.ui.viewwallpaperactivity.ShowWallpaperActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivityHomeBinding
import com.afica.wallpaper.utils.FileManager
import com.afica.wallpaper.utils.ImagePicker
import com.afica.wallpaper.utils.VideoPicker

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>()
{


    companion object {
        fun startNewTask(activity: Activity) {
            val intent = Intent(activity, HomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            activity.startActivity(intent)
        }
    }

    override fun provideViewBinding(): ActivityHomeBinding {
        return ActivityHomeBinding.inflate(layoutInflater)
    }

    private lateinit var imagePicker: ImagePicker
    private lateinit var videoPicker: VideoPicker



    override fun initViews() {
        super.initViews()

        FileManager.deleteAllExportedVideos(this)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as NavHostFragment
        val navController = navHostFragment.navController
        val popupMenu = PopupMenu(this, null)
        popupMenu.inflate(R.menu.bottom_menu)
        // Dùng đúng extension function từ SmoothBottomBar
        viewBinding.bottomBar.setupWithNavController(popupMenu.menu,navController)

        // Show/Hide bottom bar tùy destination
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment, R.id.favoriteFragment,R.id.historyFragment -> showBottomNavigationBar(true)
                else -> showBottomNavigationBar(false)
            }
        }

        // Xóa ảnh đã chọn trước đó
        FileManager.deleteAllImages(this)

        // Khởi tạo ImagePicker và VideoPicker
        imagePicker = ImagePicker(this)
        videoPicker = VideoPicker(this)

        viewBinding.apply {
            importBtn.setOnClickListener {
                        imagePicker.pickImage { imagePath ->
                            AppMemmory.currentImagePath = imagePath
                            startShowWallpaperActivity()
                        }
            }
            importLiveBtn.setOnClickListener {
                        videoPicker.pickVideo { videoPath ->
                            AppMemmory.currentVideoPath = videoPath
                            startShowLiveWallpaperActivity()
                        }
            }
        }




    }

    private fun showBottomNavigationBar(show: Boolean) {

        if (!show) {

            viewBinding.bottomBar.visibility = View.GONE


        } else {
            viewBinding.bottomBar.visibility = View.VISIBLE

        }
    }






    private fun startShowWallpaperActivity() {
        startActivity(Intent(this@HomeActivity, ShowWallpaperActivity::class.java))
    }

    private fun startShowLiveWallpaperActivity() {
        startActivity(Intent(this@HomeActivity, ShowLiveWallpaperActivity::class.java))
    }

    private fun initBannerAd() {

    }

    override fun onResume() {
        super.onResume()
        initBannerAd()
    }


}
