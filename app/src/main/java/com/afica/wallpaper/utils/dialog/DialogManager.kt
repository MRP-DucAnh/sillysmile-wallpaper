package com.afica.wallpaper.utils.dialog

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.afica.wallpaper.R
import com.afica.wallpaper.databinding.DialogRatingBinding
import com.afica.wallpaper.databinding.DialogWarningBinding

class DialogManager {
    companion object {
        private var ratingDialog: Dialog? = null // Lưu dialog để có thể gọi dismiss()
        fun showRatingDialog(context: Context, onRatingSelected: (Int) -> Unit) {
            // Inflate the dialog layout

            // Create the dialog
            val dialog = Dialog(context)
            dialog.setContentView(R.layout.dialog_rating)
            dialog.setCancelable(true)
            dialog.setCanceledOnTouchOutside(true)

            // Set dialog window properties
            val window = dialog.window
            window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window?.setGravity(Gravity.CENTER)

            // Find views by ID
            val star1 = dialog.findViewById<ImageView>(R.id.star1)
            val star2 = dialog.findViewById<ImageView>(R.id.star2)
            val star3 = dialog.findViewById<ImageView>(R.id.star3)
            val star4 = dialog.findViewById<ImageView>(R.id.star4)
            val star5 = dialog.findViewById<ImageView>(R.id.star5)
            val xBtn = dialog.findViewById<ImageView>(R.id.xBtn)

            val starViews = listOf(star1, star2, star3, star4, star5)

            var selectedRating = 0

            // Function to update star states
            fun updateStars(rating: Int) {
                selectedRating = rating
                for (i in starViews.indices) {
                    starViews[i].setImageResource(
                        if (i < rating) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                    )
                }
            }

            val handler = Handler(Looper.getMainLooper())

            // Handle star clicks
            for (i in starViews.indices) {
                starViews[i].setOnClickListener {
                    updateStars(i + 1)
                    Toast.makeText(context, context.getString(R.string.thanks_for_rating), Toast.LENGTH_SHORT).show()
                    onRatingSelected(selectedRating)

                    handler.postDelayed({
                        if (dialog.isShowing) {
                            dialog.dismiss()
                        }
                    }, 1000)
                }
            }

            // Handle close button click
            xBtn.setOnClickListener {
                dialog.dismiss()
            }

            ratingDialog = dialog // Lưu tham chiếu
            // Show the dialog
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
            val btnGoToSetting = dialog.findViewById<TextView>(R.id.DeleteBtn)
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
    }
}
