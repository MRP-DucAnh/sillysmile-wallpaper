package com.afica.wallpaper.data

import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel

object AppMemmory {

    //truyền vị trí của wallpaper đã chọn từ mà home tới màn show
    var currentWallpapersPos: Int = 0

    var currentImagePath: String = ""

    var currentImageGalleryPath:String =""

    var currentVideoPath: String = ""

    var setWhichScreen:String ="HOME"

    var currentWallpaper: WallpaperModel = WallpaperModel()

    var currentDoubleWallpaper: DoubleWallpaperModel = DoubleWallpaperModel()

    var currentLiveWallpaper: LiveWallpaperModel = LiveWallpaperModel()

    var sourceWallpaper: String = "all"

    var isGoFromSetting: Boolean = false
}