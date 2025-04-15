package com.afica.wallpaper.utils.handledoubleclick

import android.view.View

class OnSafeClickListener(
    private val interval: Long = 1000L, // Thời gian chặn (1 giây)
    private val onSafeClick: (View) -> Unit
) : View.OnClickListener {
    private var lastClickTime: Long = 0

    override fun onClick(v: View) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < interval) {
            return  // Bỏ qua nếu click quá nhanh
        }
        lastClickTime = currentTime
        onSafeClick(v)
    }
}

fun View.setSafeOnClickListener(interval: Long = 1000L, onSafeClick: (View) -> Unit) {
    this.setOnClickListener(OnSafeClickListener(interval, onSafeClick))
}