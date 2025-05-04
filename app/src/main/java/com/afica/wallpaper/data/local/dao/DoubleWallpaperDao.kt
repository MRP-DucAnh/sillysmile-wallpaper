package com.afica.wallpaper.data.local.dao

import androidx.room.*
import com.afica.wallpaper.data.local.entities.DoubleWallpaperEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DoubleWallpaperDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubleWallpaper(doubleWallpaper: DoubleWallpaperEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubleWallpapers(doubleWallpapers: List<DoubleWallpaperEntity>)

    @Update
    suspend fun updateDoubleWallpaper(doubleWallpaper: DoubleWallpaperEntity)

    @Delete
    suspend fun deleteDoubleWallpaper(doubleWallpaper: DoubleWallpaperEntity)

    @Query("SELECT * FROM r_double_wallpapers WHERE liked = 1")
    suspend fun getLikedDoubleWallpapers(): List<DoubleWallpaperEntity>

    @Query("SELECT * FROM r_double_wallpapers WHERE liked = 1")
    fun getLikedDoubleWallpapersFlow(): Flow<List<DoubleWallpaperEntity>>

    @Query("SELECT * FROM r_double_wallpapers WHERE isUsed = 1")
    fun getUsedDoubleWallpapersFlow(): Flow<List<DoubleWallpaperEntity>>

    @Query("SELECT * FROM r_double_wallpapers ")
    fun getAllDoubleWallpapersFlow(): Flow<List<DoubleWallpaperEntity>>

    @Query("SELECT * FROM r_double_wallpapers WHERE isUsed = 1")
    suspend fun getUsedDoubleWallpapers(): List<DoubleWallpaperEntity>

    @Query("SELECT * FROM r_double_wallpapers WHERE id = :id LIMIT 1")
    suspend fun getDoubleWallpaperById(id: String): DoubleWallpaperEntity?

    @Query("DELETE FROM r_double_wallpapers WHERE liked = 1")
    suspend fun deleteAllLikedDoubleWallpapers()

    @Query("DELETE FROM r_double_wallpapers WHERE isUsed = 1")
    suspend fun deleteAllUsedDoubleWallpapers()
}
