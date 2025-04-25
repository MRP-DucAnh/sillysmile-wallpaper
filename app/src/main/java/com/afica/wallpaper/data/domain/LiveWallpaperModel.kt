package com.afica.wallpaper.data.domain

import java.util.Date
import java.util.UUID

data class LiveWallpaperModel (
    val id: String = UUID.randomUUID().toString(),
    val createdAt: Date = Date(),
    var path:String = "",
    var thumbnailPath:String ="",
    var isPlaying: Boolean = false,
    var liked:Boolean = false,
    var isUsed:Boolean = false,
){

}