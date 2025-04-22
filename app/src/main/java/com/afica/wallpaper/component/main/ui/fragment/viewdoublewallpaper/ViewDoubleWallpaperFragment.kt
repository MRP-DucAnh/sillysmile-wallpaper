package com.afica.wallpaper.component.main.ui.fragment.viewdoublewallpaper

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
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.FragmentViewDoubleWallpaperBinding
import com.afica.wallpaper.databinding.FragmentViewWallpaperBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.afica.wallpaper.utils.shareimg.ImageUtils
import com.afica.wallpaper.utils.wallpaperhelper.WallpaperHelper
import com.bumptech.glide.Glide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class ViewDoubleWallpaperFragment : BaseFragment<FragmentViewDoubleWallpaperBinding>() {

    private val viewModel: ViewDoubleWallpaperViewModel by viewModels()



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
                applyWallpaper(WallpaperManager.FLAG_LOCK, currentDoubleWallpaper.lockScreenPath)
            }
            if(isSetHomeScreen == true ){
                applyWallpaper(WallpaperManager.FLAG_SYSTEM, currentDoubleWallpaper.homeScreenPath)
            }
        }
        setUpToolBar()
    }

    override fun initObserver() {
        super.initObserver()
        setupWallpaperOptionStates()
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

    private fun applyWallpaper(type: Int, imagePath:String) {
        showLoading()
        if (!imagePath.isNullOrEmpty()) {
            lifecycleScope.launch {
                val bitmap = loadBitmap(imagePath)
                if (bitmap != null) {
                    WallpaperHelper.applyWallpaper(requireContext(), bitmap, type)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Failed to load image",
                        Toast.LENGTH_SHORT
                    ).show()
                    hideLoading()
                }
            }
        } else {
            hideLoading()
            Toast.makeText(requireContext(), "No image selected", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun loadBitmap(imagePath: String): Bitmap? {
        Log.d("ViewWallPaperFragment", "loadBitmap: $imagePath")
        return withContext(Dispatchers.IO) {
            ImageUtils.downloadBitmap(requireContext(), imagePath)
        }
    }
}