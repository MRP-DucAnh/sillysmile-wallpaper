package com.afica.wallpaper.utils.dialog

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.afica.wallpaper.R

class SuccessDialogFragment : DialogFragment() {

    private var title: String? = null
//    private var listener: SuccessDialogListener? = null
//
//    fun setSuccessDialogListener(listener: SuccessDialogListener) {
//        this.listener = listener
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = arguments?.getString("title")
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_success)
        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            attributes = attributes.apply {
                gravity = Gravity.CENTER
            }
        }

        dialog.findViewById<TextView>(R.id.tvTitleRemove)?.text = title

        dialog.findViewById<LinearLayout>(R.id.leftBtn)?.setOnClickListener {
            dismiss()

            // Gửi kết quả về cho Activity
            parentFragmentManager.setFragmentResult("success_dialog_result", Bundle().apply {
                putBoolean("go_home", true)
            })
        }

        dialog.findViewById<View>(R.id.rightBtn)?.setOnClickListener {
            dismiss()
//            listener?.onRightClicked()
            parentFragmentManager.setFragmentResult("success_dialog_result", Bundle().apply {
                putBoolean("is_share", true)
            })
        }

        dialog.setCancelable(true)
        return dialog
    }

    companion object {
        fun newInstance(title: String): SuccessDialogFragment {
            val fragment = SuccessDialogFragment()
            val args = Bundle().apply {
                putString("title", title)
            }
            fragment.arguments = args
            return fragment
        }
    }
}

//interface SuccessDialogListener {
//    fun onLeftClicked()
//    fun onRightClicked()
//}


