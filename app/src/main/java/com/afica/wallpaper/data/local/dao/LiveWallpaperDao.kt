package com.afica.wallpaper.data.local.dao

import androidx.room.*
import com.afica.wallpaper.data.local.entities.LiveWallpaperEntity
import com.afica.wallpaper.data.local.entities.WallpaperEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LiveWallpaperDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveWallpaper(liveWallpaper: LiveWallpaperEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveWallpapers(liveWallpapers: List<LiveWallpaperEntity>)

    @Update
    suspend fun updateLiveWallpaper(liveWallpaper: LiveWallpaperEntity)

    @Delete
    suspend fun deleteLiveWallpaper(liveWallpaper: LiveWallpaperEntity)

    @Query("SELECT * FROM r_live_wallpapers WHERE liked = 1")
    fun getLikedLiveWallpapers(): List<LiveWallpaperEntity>

    @Query("SELECT * FROM r_live_wallpapers  WHERE liked = 1")
    fun getLikedLiveWallpapersFlow(): Flow<List<LiveWallpaperEntity>>

    @Query("SELECT * FROM r_live_wallpapers  WHERE isUsed = 1")
    fun getUsedLiveWallpapersFlow(): Flow<List<LiveWallpaperEntity>>

    @Query("SELECT * FROM r_live_wallpapers")
    fun getAllLiveWallpapersFlow(): Flow<List<LiveWallpaperEntity>>

    @Query("SELECT * FROM r_live_wallpapers WHERE isUsed = 1")
    suspend fun getUsedLiveWallpapers(): List<LiveWallpaperEntity>

    @Query("SELECT * FROM r_live_wallpapers WHERE id = :id LIMIT 1")
    suspend fun getLiveWallpaperById(id: String): LiveWallpaperEntity?

    @Query("DELETE FROM r_live_wallpapers WHERE liked = 1")
    suspend fun deleteAllLikedLiveWallpapers()

    @Query("DELETE FROM r_live_wallpapers WHERE isUsed = 1")
    suspend fun deleteAllUsedLiveWallpapers()
}
