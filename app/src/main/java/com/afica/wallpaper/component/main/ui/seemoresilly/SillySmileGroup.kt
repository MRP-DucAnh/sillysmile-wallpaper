package com.afica.wallpaper.component.main.ui.seemoresilly

import com.afica.wallpaper.data.domain.LiveWallpaperModel

data class SillySmileGroup(
    val largeItem: LiveWallpaperModel,
    val smallItem1: LiveWallpaperModel,
    val smallItem2: LiveWallpaperModel,
    val isLargeOnLeft: Boolean
)
