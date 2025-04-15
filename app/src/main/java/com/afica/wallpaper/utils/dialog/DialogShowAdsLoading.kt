package com.afica.wallpaper.utils.dialog

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.afica.wallpaper.R
import com.afica.wallpaper.databinding.DialogLoadingAdsBinding
import com.afica.wallpaper.utils.Logger

class DialogShowAdsLoading : DialogFragment() {

    var onDismissDialog: (() -> Unit)? = null

    private lateinit var viewBinding: DialogLoadingAdsBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.setOnShowListener {
            val window = dialog.window
            if (window != null) {
                window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
//                window.setBackgroundDrawable(ColorDrawable(ContextCompat.getColor(requireContext(),R.color.blue2)))
                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            }
        }
        return dialog
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        viewBinding = DialogLoadingAdsBinding.inflate(layoutInflater)
        return viewBinding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialogTheme)
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    fun showDialog(fragmentManager: FragmentManager, delay: Long = 1500L) {
        if (!isVisible && !isAdded) {
            try {
                show(fragmentManager, "Show Dialog Loading")
            } catch (e: IllegalStateException) {
                Logger.e("DialogShowAdsLoading1 : " + e.message)
            }
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    dismiss()
                    onDismissDialog?.invoke()
                } catch (e: Exception) {
                    onDismissDialog?.invoke()
                    Logger.e("DialogShowAdsLoading2 : " + e.message)
                }
            }, delay)

        }
    }
}