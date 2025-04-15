package com.afica.wallpaper.component.main.ui.showwallpaper

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class WallpaperViewModel : ViewModel() {

    private val _setWallpaperEvent = MutableSharedFlow<Int>()
    val setWallpaperEvent = _setWallpaperEvent.asSharedFlow()

    suspend fun setWallpaper(type: Int) {
        _setWallpaperEvent.emit(type)
    }

    companion object {
        const val HOME_SCREEN = 1
        const val LOCK_SCREEN = 2
        const val BOTH = 3
    }
}
