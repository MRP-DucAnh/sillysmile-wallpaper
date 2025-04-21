package com.afica.wallpaper.component.main.ui.showwallpaper

import android.app.Dialog
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.afica.wallpaper.R
import com.afica.wallpaper.component.main.ui.bottombarfragment.home.HomeViewModel
import com.afica.wallpaper.databinding.FragmentSetAsBottomDialogBinding
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SetAsBottomDialogFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentSetAsBottomDialogBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels({ requireActivity() }) // Dùng chung ViewModel với Activity
    private var selectedOption: Int? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.setDimAmount(0.4f) // Độ tối của màn trước đó

            setOnShowListener {
                // Ẩn cả status bar & navigation bar
                hideSystemUI()
                val bottomSheet =
                    findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) as FrameLayout
                bottomSheet.setBackgroundResource(android.R.color.transparent)

                // Mở rộng bottom sheet
                val behavior = BottomSheetBehavior.from(bottomSheet)
                behavior.peekHeight = BottomSheetBehavior.PEEK_HEIGHT_AUTO
                behavior.state = BottomSheetBehavior.STATE_EXPANDED


                //do thanh dieu huong day dialog len
                bottomSheet.post {
                    val navBarHeight = getNavigationBarHeight()
                    bottomSheet.setPadding(0, 0, 0, - navBarHeight)
                }

            }

            // Ẩn system bar
            val windowInsetsController = WindowInsetsControllerCompat(window!!, window!!.decorView)
            windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSetAsBottomDialogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSetHomeScreen.setOnClickListener {
            selectedOption = HomeViewModel.HOME_SCREEN
            updateSelection()
        }

        binding.btnSetLockScreen.setOnClickListener {
            selectedOption = HomeViewModel.LOCK_SCREEN
            updateSelection()
        }

        binding.btnSetBoth.setOnClickListener {
            selectedOption = HomeViewModel.BOTH
            updateSelection()
        }

        binding.applyBtn.setOnClickListener {
            selectedOption?.let { option ->
                lifecycleScope.launch {
                    viewModel.setWallpaper(option)
                    dismiss()
                }
            } ?: Toast.makeText(requireContext(), "Hãy chọn vị trí cần đặt hình nền!", Toast.LENGTH_SHORT).show()
        }

        binding.cancelBtn.setSafeOnClickListener {
            dismiss()
        }
    }
    private fun updateSelection() {
        binding.selectHomeScreen.isChecked = selectedOption == WallpaperViewModel.HOME_SCREEN
        binding.selectLockScreen.isChecked = selectedOption == WallpaperViewModel.LOCK_SCREEN
        binding.selectBoth.isChecked = selectedOption == WallpaperViewModel.BOTH
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun hideSystemUI() {
        requireDialog().window?.let { window ->
            val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars()) // Ẩn thanh trạng thái + điều hướng
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            // Thay thế setDecorFitsSystemWindows(false) cho Android 30 trở lên
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false)
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                or View.SYSTEM_UI_FLAG_FULLSCREEN
                                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        )
            }
        }
    }

    private fun getNavigationBarHeight(): Int {
        val resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        return if (resourceId > 0) resources.getDimensionPixelSize(resourceId) else 0
    }

}
