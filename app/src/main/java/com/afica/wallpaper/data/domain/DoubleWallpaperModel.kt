package com.afica.wallpaper.data.domain

import java.util.Date
import java.util.UUID

class DoubleWallpaperModel (
    val id: String = UUID.randomUUID().toString(),
    val createdAt: Date = Date(),
    var lockScreenPath:String = "",
    var homeScreenPath:String ="",
    var liked:Boolean = false,
    var isUsed:Boolean = false,
    var style: String = ""
){
}