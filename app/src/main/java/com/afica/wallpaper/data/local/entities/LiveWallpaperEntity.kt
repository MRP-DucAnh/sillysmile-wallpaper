package com.afica.wallpaper.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "r_live_wallpapers")
data class LiveWallpaperEntity(
    @PrimaryKey val id: String,
    val createdAt: Date,
    val path: String,
    val thumbnailPath: String,
    val isPlaying: Boolean,
    val liked: Boolean,
    val isUsed: Boolean
)
