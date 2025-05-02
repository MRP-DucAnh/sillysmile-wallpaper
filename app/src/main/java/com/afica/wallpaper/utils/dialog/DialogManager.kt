package com.afica.wallpaper.utils.dialog

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.afica.wallpaper.R
import com.afica.wallpaper.databinding.DialogRatingBinding
import com.afica.wallpaper.databinding.DialogWarningBinding
import com.afica.wallpaper.databinding.ViewLoadingDialogBinding

class DialogManager {
    companion object {
        private var ratingDialog: Dialog? = null // Lưu dialog để có thể gọi dismiss()
        fun showRatingDialog(context: Context, onRatingSelected: (Int) -> Unit) {
            val dialog = Dialog(context)
            dialog.setContentView(R.layout.dialog_rating)
            dialog.setCancelable(true)
            dialog.setCanceledOnTouchOutside(true)

            val window = dialog.window
            window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window?.setGravity(Gravity.CENTER)

            // Views
            val star1 = dialog.findViewById<ImageView>(R.id.star1)
            val star2 = dialog.findViewById<ImageView>(R.id.star2)
            val star3 = dialog.findViewById<ImageView>(R.id.star3)
            val star4 = dialog.findViewById<ImageView>(R.id.star4)
            val star5 = dialog.findViewById<ImageView>(R.id.star5)
            val cancelBtn = dialog.findViewById<TextView>(R.id.CancelBtn)
            val sendBtn = dialog.findViewById<TextView>(R.id.sendBtn)

            val starViews = listOf(star1, star2, star3, star4, star5)
            var selectedRating = 0

            fun updateStars(rating: Int) {
                selectedRating = rating
                for (i in starViews.indices) {
                    starViews[i].setImageResource(
                        if (i < rating) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                    )
                }
            }

            // Star click
            for (i in starViews.indices) {
                starViews[i].setOnClickListener {
                    updateStars(i + 1)
                }
            }

            // Cancel button
            cancelBtn.setOnClickListener {
                dialog.dismiss()
            }

            // Send button
            sendBtn.setOnClickListener {
                if (selectedRating == 0) {
                    Toast.makeText(context, context.getString(R.string.please_select_rating), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, context.getString(R.string.thanks_for_rating), Toast.LENGTH_SHORT).show()
                    onRatingSelected(selectedRating)
                    dialog.dismiss()
                }
            }

            ratingDialog = dialog
            dialog.show()
        }

        fun dismissRatingDialog() {
            ratingDialog?.dismiss()
            ratingDialog = null
        }

        fun showWarning(context: Context, title: String, message: String, onConfirm: () -> Unit, onCancel: () -> Unit){
            val binding = DialogWarningBinding.inflate(LayoutInflater.from(context))
            val dialog = Dialog(context)
            dialog.setContentView(binding.root)
            dialog.setCancelable(true)
            dialog.setCanceledOnTouchOutside(true)

            // Check for null window
            val window = dialog.window ?: return

            // Setup dialog properties
            window.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window.setGravity(Gravity.CENTER)
        }



        fun showPermissionWarning(
            context: Context,
            title: String,
            message: String,
            onGoToSetting: () -> Unit,
            onCancel: () -> Unit
        ) {
            val dialog = Dialog(context)
            dialog.setContentView(R.layout.dialog_warning)
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            val tvTitle = dialog.findViewById<TextView>(R.id.tvTitleRemove)
            val tvDescription = dialog.findViewById<TextView>(R.id.tvDescriptRemove)
            val btnCancel = dialog.findViewById<TextView>(R.id.CancelBtn)
            val btnGoToSetting = dialog.findViewById<TextView>(R.id.okBtn)
            dialog.setCancelable(true)
            dialog.setCanceledOnTouchOutside(true)

            // Check for null window
            val window = dialog.window ?: return

            // Setup dialog properties
            window.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window.setGravity(Gravity.CENTER)

            tvTitle.text = title
            tvDescription.text = message

            btnCancel.setOnClickListener {
                onCancel()
                dialog.dismiss()
            }

            btnGoToSetting.setOnClickListener {
                onGoToSetting()
                dialog.dismiss()
            }

            dialog.show()
        }

        fun loadingDialog(context: Context, delayMillis: Long = 5500): Dialog {
            val dialog = Dialog(context)
            val binding = ViewLoadingDialogBinding.inflate(dialog.layoutInflater)

            dialog.setContentView(binding.root)
            // Check for null window
            val window = dialog.window ?: return dialog

            // Setup dialog properties
            window.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window.setGravity(Gravity.CENTER)

            dialog.setCancelable(false)  // Không cho phép đóng khi bấm ngoài dialog
            dialog.setCanceledOnTouchOutside(false)  // Không cho phép đóng khi chạm ngoài dialog

            dialog.show()  // Hiển thị dialog

            // Dùng Handler để đóng dialog sau một khoảng thời gian
            Handler(Looper.getMainLooper()).postDelayed({
                if (dialog.isShowing) {
                    dialog.dismiss()  // Đóng dialog sau thời gian
                }
            }, delayMillis)

            return dialog  // Trả về đối tượng dialog
        }

        fun showDeleteDialog(
            context: Context,
            gravity: Int,
            onDeleteConfirmed: () -> Unit,
            onCancel: (() -> Unit)? = null, // 👈 Thêm callback Cancel (optional)
            title: String = context.getString(R.string.areusure),
            description: String = context.getString(R.string.removeorno )
        ) {
            val dialog = Dialog(context)
            dialog.setContentView(R.layout.dialog_warning)

            val window = dialog.window
            if (window == null) {
                return
            }
            dialog.window?.setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            // Set position
            val windowAttribute: WindowManager.LayoutParams = window.attributes
            windowAttribute.gravity = gravity
            window.attributes = windowAttribute

            // Set cancelable when click outside of dialog
            dialog.setCancelable(gravity == Gravity.CENTER)

            val titleTextView = dialog.findViewById<TextView>(R.id.tvTitleRemove)
            val descriptionTextView = dialog.findViewById<TextView>(R.id.tvDescriptRemove)

            // Set the text values
            titleTextView.text = title
            descriptionTextView.text = description

            val selectCancel = dialog.findViewById<View>(R.id.CancelBtn)
            val selectDelete = dialog.findViewById<View>(R.id.okBtn)

            selectCancel.setOnClickListener {
                onCancel?.invoke() // 👈 Gọi callback Cancel nếu có
                dialog.dismiss()
            }

            selectDelete.setOnClickListener {
                onDeleteConfirmed.invoke()
                dialog.dismiss()
            }

            dialog.show()
        }


        fun showSuccessDialog(
            context: Context,
            gravity: Int = Gravity.CENTER,
            onLeftClicked: () -> Unit,
            onRightClicked: () -> Unit,
            title: String = context.getString(R.string.applysuccess),
        ): Dialog {
//            if (context !is Activity || context.isFinishing || context.isDestroyed) return
            val dialog = Dialog(context)
            dialog.setContentView(R.layout.dialog_success)

            val window = dialog.window
            if (window == null) {
                return dialog
            }
            dialog.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            // Set position
            val windowAttribute: WindowManager.LayoutParams = window.attributes
            windowAttribute.gravity = gravity
            window.attributes = windowAttribute

            // Set cancelable when click outside of dialog
            dialog.setCancelable(gravity == Gravity.CENTER)

            val titleTextView = dialog.findViewById<TextView>(R.id.tvTitleRemove)


            // Set the text values
            titleTextView.text = title


            val leftBtn = dialog.findViewById<View>(R.id.leftBtn)
            val rightBtn = dialog.findViewById<View>(R.id.rightBtn)

            leftBtn.setOnClickListener {
                onLeftClicked.invoke()
                dialog.dismiss()
            }

            rightBtn.setOnClickListener {
                onRightClicked.invoke()
                dialog.dismiss()
            }

            dialog.show()
            return dialog
        }




    }
}
