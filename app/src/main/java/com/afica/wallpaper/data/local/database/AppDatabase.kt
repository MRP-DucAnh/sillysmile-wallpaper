package com.afica.wallpaper.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.afica.wallpaper.data.local.dao.WallpaperDao
import com.afica.wallpaper.data.local.dao.LiveWallpaperDao
import com.afica.wallpaper.data.local.dao.DoubleWallpaperDao
import com.afica.wallpaper.data.local.entities.WallpaperEntity
import com.afica.wallpaper.data.local.entities.LiveWallpaperEntity
import com.afica.wallpaper.data.local.entities.DoubleWallpaperEntity
import com.afica.wallpaper.utils.converters.DateConverters
import com.afica.wallpaper.utils.converters.HashMapConverter
import com.afica.wallpaper.utils.converters.ListConverter

@Database(
    entities = [
        WallpaperEntity::class,
        LiveWallpaperEntity::class,
        DoubleWallpaperEntity::class
    ],
    version = 1, exportSchema = false
)
@TypeConverters(
    *[DateConverters::class, HashMapConverter::class, ListConverter::class]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wallpaperDao(): WallpaperDao
    abstract fun liveWallpaperDao(): LiveWallpaperDao
    abstract fun doubleWallpaperDao(): DoubleWallpaperDao
}
