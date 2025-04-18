package com.afica.wallpaper.component.main.ui.home

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import com.afica.wallpaper.BuildConfig
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity
import com.afica.wallpaper.component.main.ui.settings.SettingsActivity
import com.afica.wallpaper.component.main.ui.showlivewallpaper.ShowLiveWallpaperActivity
import com.afica.wallpaper.component.main.ui.showwallpaper.ShowWallpaperActivity
import com.afica.wallpaper.data.database.AppMemmory
import com.afica.wallpaper.databinding.ActivityHomeBinding
import com.afica.wallpaper.di.HomeAdInter
import com.afica.wallpaper.utils.FileManager
import com.afica.wallpaper.utils.ImagePicker
import com.afica.wallpaper.utils.VideoPicker
import com.google.android.material.bottomnavigation.BottomNavigationView

import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>()
//    , PermissionRequest.Listener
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

    // Khởi tạo danh sách quyền dựa trên minSdk
//    private val permissions by lazy {
//        mutableListOf(Manifest.permission.SET_WALLPAPER).apply {
//            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) { // Android 9 trở xuống
//                add(Manifest.permission.READ_EXTERNAL_STORAGE)
//                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
//            }
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // Android 10+
//                add(Manifest.permission.ACCESS_MEDIA_LOCATION)
//            }
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
//                add(Manifest.permission.READ_MEDIA_VIDEO)
//            }
//        }
//    }

    // Khởi tạo permission request
//    private val permissionRequest by lazy {
//        permissionsBuilder(permissions).build()
//    }

    override fun initViews() {
        super.initViews()
//        val navHomeFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainerView)
//        val navController = navHomeFragment!!.findNavController()
//        val popupMenu = PopupMenu(this, null)
//        popupMenu.inflate(R.menu.bottom_menu)
//        viewBinding.bottomBar.setupWithNavController(popupMenu.menu, navController)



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



        // Đăng ký listener cho permission request
//        permissionRequest.addListener(this)

//        startAnimationSettingActivity()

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

        // Xử lý click import có check quyền
//        viewBinding.apply {
//            importBtn.setOnClickListener { checkPermissionsAndPickImage() }
//            importLiveBtn.setOnClickListener { checkPermissionsAndPickVideo() }
//        }

        setUpToolBarView()
    }

    private fun showBottomNavigationBar(show: Boolean) {

        if (!show) {

            viewBinding.bottomBar.visibility = View.GONE


        } else {
            viewBinding.bottomBar.visibility = View.VISIBLE

        }
    }

//    private fun checkPermissionsAndPickImage() {
//        if (permissionRequest.checkStatus().allGranted()) {
//            pickImage()
//        } else {
//            permissionRequest.send()
//        }
//    }
//
//    private fun checkPermissionsAndPickVideo() {
//        if (permissionRequest.checkStatus().allGranted()) {
//            pickVideo()
//        } else {
//            permissionRequest.send()
//        }
//    }

//    override fun onPermissionsResult(result: List<com.fondesa.kpermissions.PermissionStatus>) {
//        when {
//            result.anyPermanentlyDenied() -> showPermanentlyDeniedDialog()
//            result.anyShouldShowRationale() -> showRationaleDialog()
//            result.allGranted() -> pickImageOrVideo()
//        }
//    }

//    private fun pickImageOrVideo() {
//        if (viewBinding.importBtn.isPressed) {
//            pickImage()
//        } else if (viewBinding.importLiveBtn.isPressed) {
//            pickVideo()
//        }
//    }
//
//    private fun pickImage() {
//        imagePicker.pickImage { imagePath ->
//            AppMemmory.currentImagePath = imagePath
//            startActivity(Intent(this@HomeActivity, ShowWallpaperActivity::class.java))
//        }
//    }
//
//    private fun pickVideo() {
//        videoPicker.pickVideo { videoPath ->
//            AppMemmory.currentVideoPath = videoPath
//            startActivity(Intent(this@HomeActivity, ShowLiveWallpaperActivity::class.java))
//        }
//    }
//
//    private fun showPermanentlyDeniedDialog() {
//        // Hiển thị dialog hướng dẫn vào cài đặt cấp quyền
//        Log.d("TAG", "showPermanentlyDeniedDialog: ")
//        DialogManager.showPermissionWarning(
//            this,
//            getString(R.string.dialog_title_permission_denied),
//            getString(R.string.dialog_description_permission_denied),
//            onGoToSetting = {
//               goSettings()
//            },
//            onCancel = {
//            }
//        )
//    }
//
//    private fun showRationaleDialog() {
//        // Hiển thị dialog giải thích lý do cần quyền
//        Log.d("TAG", "showPermanentlyRationaleDialog: ")
//        DialogManager.showPermissionWarning(
//            this,
//            getString(R.string.dialog_title_permission_rationale),
//            getString(R.string.dialog_description_permission_rationale),
//            onGoToSetting = {
//                goSettings()
//            },
//            onCancel = {
//            }
//        )
//
//    }
//
//    private fun goSettings(){
//        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
//            data = Uri.fromParts("package", packageName, null)
//        }
//        startActivity(intent)
//    }

    private fun setUpToolBarView() {
        viewBinding.apply {
            toolBar.tvTitle.text = getString(R.string.app_name)
            toolBar.btnRight.visibility = View.VISIBLE
            toolBar.btnLeft.visibility = View.GONE
            toolBar.btnRight.setImageResource(R.drawable.icon_settings)
            toolBar.tvTitle.setTextColor(resources.getColor(R.color.purple, theme))
            toolBar.btnRight.setImageTintList(ColorStateList.valueOf(resources.getColor(R.color.white, theme)))
            toolBar.tvTitle.typeface = Typeface.createFromAsset(assets, "fonts/belanosima.ttf")
            toolBar.tvTitle.textSize = 28f
        }

        // Xử lý click vào nút Settings
        viewBinding.toolBar.btnRight.setOnClickListener {
            startActivity(Intent(this@HomeActivity, SettingsActivity::class.java))
        }
    }

    private fun startAnimationSettingActivity() {
        AppMemmory.currentVideoPath = "video/1.mp4"
        startActivity(Intent(this@HomeActivity, AnimationSettingActivity::class.java))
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
