package com.afica.wallpaper.data.domain

import java.util.Date
import java.util.UUID

data class WallpaperModel (
    val id: String = UUID.randomUUID().toString(),
    val createdAt: Date = Date(),
    var path:String = "",
    var liked:Boolean = false,
    var isUsed:Boolean = false,
    var style: String = ""
){
}