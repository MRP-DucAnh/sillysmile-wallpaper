package com.afica.wallpaper.component.main.ui.fragment.viewdoublewallpaper

import android.app.Dialog
import android.app.WallpaperManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.afica.wallpaper.R
import com.afica.wallpaper.base.fragment.BaseFragment
import com.afica.wallpaper.component.language.LanguageActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.viewdoblewallpaper.ViewDoubleWallpaperViewModel
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentViewDoubleWallpaperBinding
import com.afica.wallpaper.databinding.FragmentViewWallpaperBinding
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

@AndroidEntryPoint
class ViewDoubleWallpaperFragment : BaseFragment<FragmentViewDoubleWallpaperBinding>() {

    private val viewModel: ViewDoubleWallpaperViewModel by viewModels()

    private var loadingDialog: Dialog? = null


        override fun provideViewBinding(container: ViewGroup?): FragmentViewDoubleWallpaperBinding {
        return FragmentViewDoubleWallpaperBinding.inflate(layoutInflater, container, false)
    }


    override fun initViews() {
        super.initViews()
        val currentDoubleWallpaper = AppMemmory.currentDoubleWallpaper
        viewBinding.apply {
            loadImageFromAssets(currentDoubleWallpaper.lockScreenPath,lockscreenImg)
            loadImageFromAssets(currentDoubleWallpaper.homeScreenPath,homescreenImg)

        }

        viewBinding.setWallpaperButton.setSafeOnClickListener {
            val isSetHomeScreen = viewModel.isSetHomeScreenLiveData.value
            val isSetLockScreen = viewModel.isSetLockScreenLiveData.value
            if ( isSetLockScreen == true) {
                applyWallpaper(WallpaperManager.FLAG_LOCK, currentDoubleWallpaper.lockScreenPath){

                }
            }
            if(isSetHomeScreen == true ){
                applyWallpaper(WallpaperManager.FLAG_SYSTEM, currentDoubleWallpaper.homeScreenPath){

                }
            }

        }
        setUpToolBar()
    }

    override fun initObserver() {
        super.initObserver()
        setupWallpaperOptionStates()

        viewModel.wallpaperApplyStatus.observeAndApply(viewLifecycleOwner) { status ->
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

    private fun setUpToolBar(){
        viewBinding.apply {
            toolBar.btnLeft.setSafeOnClickListener {
                findNavController().navigateUp()
            }

            toolBar.tvTitle.text = getString(R.string.viewdoublewallpaper)

            toolBar.btnRight.visibility= View.VISIBLE
            toolBar.btnRightImg.setImageResource(R.drawable.ic_share)
            toolBar.btnRight.setSafeOnClickListener {
                shareDoubleWallpaper()
            }
        }

    }

    private fun setupWallpaperOptionStates() {
        viewModel.isSetLockScreenLiveData.observe(viewLifecycleOwner) { isSelected ->
            val strokeColor = if (isSelected) R.color.stroke_color_pink else R.color.stroke_color_unselected
            val tintColor = if (isSelected) R.color.text_pink_color else R.color.text_color

            viewBinding.cardLockScreen.strokeColor = ContextCompat.getColor(requireContext(), strokeColor)
            viewBinding.iconLockscreen.setColorFilter(ContextCompat.getColor(requireContext(), tintColor))
            viewBinding.tvLockscreen.setTextColor(ContextCompat.getColor(requireContext(), tintColor))

            viewBinding.cardLockscreen2.apply {
                strokeWidth = if (isSelected) resources.getDimensionPixelSize(R.dimen.card_stroke_width) else 0
            }
            viewBinding.cardLockscreen2.strokeColor = if (isSelected) ContextCompat.getColor(requireContext(), R.color.stroke_color_pink) else null ?:R.color.stroke_color_pink
        }

        viewModel.isSetHomeScreenLiveData.observe(viewLifecycleOwner) { isSelected ->
            val strokeColor = if (isSelected) R.color.stroke_color_pink else R.color.stroke_color_unselected
            val tintColor = if (isSelected) R.color.text_pink_color else R.color.text_color

            viewBinding.cardHomeScreen.strokeColor = ContextCompat.getColor(requireContext(), strokeColor)
            viewBinding.iconHomeScreen.setColorFilter(ContextCompat.getColor(requireContext(), tintColor))
            viewBinding.tvHomeScreen.setTextColor(ContextCompat.getColor(requireContext(), tintColor))


            viewBinding.cardHomeScreen2.apply {
                strokeWidth = if (isSelected) resources.getDimensionPixelSize(R.dimen.card_stroke_width) else 0
            }
            viewBinding.cardHomeScreen2.strokeColor = if (isSelected) ContextCompat.getColor(requireContext(), R.color.stroke_color_pink) else null ?:R.color.stroke_color_pink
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

    private fun shareDoubleWallpaper(){

    }

//    private fun CheckAndApplyWallpaper(){
//        val currentDoubleWallpaper = AppMemmory.currentDoubleWallpaper
//            val isSetHomeScreen = viewModel.isSetHomeScreenLiveData.value == true
//            val isSetLockScreen = viewModel.isSetLockScreenLiveData.value == true
//            var lockSuccess = false
//            var homeSuccess = false
//            if ( isSetLockScreen == true) {
//                applyWallpaper(WallpaperManager.FLAG_LOCK, currentDoubleWallpaper.lockScreenPath,
//                    applySuccess = {
//                        it->lockSuccess = it
//                    }
//                    )
//            }
//            if(isSetHomeScreen == true ){
//                applyWallpaper(WallpaperManager.FLAG_SYSTEM, currentDoubleWallpaper.homeScreenPath,
//                    applySuccess = {
//                            it->lockSuccess = it
//                    })
//            }
//
//
//        if (isSetLockScreen && isSetLockScreen && lockSuccess && homeSuccess ){
//            showDialogSuccess()
//        } else if((isSetLockScreen && lockSuccess) || (isSetHomeScreen && homeSuccess)){
//            showDialogSuccess()
//        }
//
//    }

//    private fun showDialogSuccess(){
//        if (successDialog?.isShowing == true) return
//        successDialog = DialogManager.showSuccessDialog(
//            context = requireContext(),
//            onLeftClicked = {
//                successDialog?.dismiss()
//                successDialog = null
//            },
//            onRightClicked = {
//                successDialog?.dismiss()
//                successDialog = null
//            },
//            title = getString(R.string.applysuccess)
//        )
//    }

    private fun showDialogSuccess() {
//        val fragment = SuccessDialogFragment.newInstance(getString(R.string.applysuccess))
//        fragment.setClickListeners(
//            onLeftClicked = { HomeActivity.startNewTask(requireActivity()) },
//            onRightClicked = { /* your action */ }
//        )
//        fragment.show(childFragmentManager, "SuccessDialog")
        val dialog = SuccessDialogFragment.newInstance(getString(R.string.applysuccess))
//        dialog.setSuccessDialogListener(object : SuccessDialogListener {
//            override fun onLeftClicked() {
//                // Xử lý nút trái
//            }
//
//            override fun onRightClicked() {
//                // Xử lý nút phải
//            }
//        })
        dialog.show(childFragmentManager, "SuccessDialog")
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
                    WallpaperHelper.applyWallpaper(requireContext(), bitmap, type,
                        object : WallpaperHelper.WallpaperCallback {
                            override fun onSuccess() {
                                if (type == WallpaperManager.FLAG_LOCK) {
//                                    showToast(getString(R.string.set_lock_wallpaper_success))
                                    viewModel.updateWallpaperStatus(lockSuccess = true, homeSuccess = viewModel.wallpaperApplyStatus.value?.second == true)
                                } else {
//                                    showToast(getString(R.string.set_home_wallpaper_success))
                                    viewModel.updateWallpaperStatus(lockSuccess = viewModel.wallpaperApplyStatus.value?.first == true, homeSuccess = true)
                                }
                                applySuccess.invoke(true)
                            }

                            override fun onFailure(e: Exception?) {
                                hideLoading1()
                                if (type == WallpaperManager.FLAG_LOCK) {
                                    showToast(getString(R.string.set_lock_wallpaper_failed))
                                    viewModel.updateWallpaperStatus(lockSuccess = false, homeSuccess = viewModel.wallpaperApplyStatus.value?.second == true)
                                } else {
                                    showToast(getString(R.string.set_home_wallpaper_failed))
                                    viewModel.updateWallpaperStatus(lockSuccess = viewModel.wallpaperApplyStatus.value?.first == true, homeSuccess = false)
                                }
                            }
                        }
                    )
                } else {
                    hideLoading1()
                    Toast.makeText(requireContext(), "Failed to load image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }




    private suspend fun loadBitmap(imagePath: String): Bitmap? {
        Log.d("ViewWallPaperFragment", "loadBitmap: $imagePath")
        return withContext(Dispatchers.IO) {
            ImageUtils.downloadBitmap(requireContext(), imagePath)
        }
    }



    private fun showLoading1() {
        if (loadingDialog?.isShowing == true) return
        loadingDialog = DialogManager.loadingDialog(requireContext(), delayMillis = 5000)
    }

    private fun hideLoading1() {
        loadingDialog?.dismiss()
        loadingDialog = null
    }

}