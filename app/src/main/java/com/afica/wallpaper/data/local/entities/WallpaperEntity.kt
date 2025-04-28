package com.afica.wallpaper.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "r_wallpapers")
data class WallpaperEntity(
    @PrimaryKey val id: String,
    val createdAt: Date,
    val path: String,
    val liked: Boolean,
    val isUsed: Boolean,
    val style: String
)
