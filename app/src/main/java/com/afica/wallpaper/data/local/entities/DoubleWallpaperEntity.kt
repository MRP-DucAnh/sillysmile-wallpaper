package com.afica.wallpaper.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

@Entity(tableName = "r_double_wallpapers")
data class DoubleWallpaperEntity(
    @PrimaryKey val id: String,
    val createdAt: Date,
    val lockScreenPath: String,
    val homeScreenPath: String,
    val liked: Boolean,
    val isUsed: Boolean
) {
}