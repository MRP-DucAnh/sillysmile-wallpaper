package com.afica.wallpaper.utils

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.net.ConnectivityManager

object Utils {
    fun showAlertDialog(
        context: Context?,
        strTitle: String?,
        strText: String?,
        buttonOkText: String?,
        buttonCancelText: String?,
        cancelable: Boolean,
        okListener: DialogInterface.OnClickListener?,
        cancelListener: DialogInterface.OnClickListener?
    ) {
        val alertDialogBuilder = AlertDialog.Builder(context)
        alertDialogBuilder.setTitle(strTitle)
        alertDialogBuilder.setMessage(strText)
        alertDialogBuilder.setPositiveButton(buttonOkText, okListener)
        alertDialogBuilder.setNegativeButton(buttonCancelText, cancelListener)
        alertDialogBuilder.setCancelable(cancelable)
        val alertDialog: Dialog = alertDialogBuilder.create()
        alertDialog.show()
    }

    fun isConnected(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.isAvailable && networkInfo.isConnected
    }

}