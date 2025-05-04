package com.afica.wallpaper.data.local.dao
import androidx.room.*
import com.afica.wallpaper.data.local.entities.WallpaperEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WallpaperDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpaper(wallpaper: WallpaperEntity)

    @Update
    suspend fun updateWallpaper(wallpaper: WallpaperEntity)

    @Delete
    suspend fun deleteWallpaper(wallpaper: WallpaperEntity)

    @Query("SELECT * FROM r_wallpapers WHERE liked = 1")
    suspend fun getLikedWallpapers(): List<WallpaperEntity>

    @Query("SELECT * FROM r_wallpapers WHERE isUsed = 1")
    suspend fun getUsedWallpapers(): List<WallpaperEntity>

    @Query("SELECT * FROM r_wallpapers WHERE liked = 1")
    fun getLikedWallpapersFlow(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM r_wallpapers WHERE isUsed = 1")
    fun getUsedWallpapersFlow(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM r_wallpapers")
    fun getAllWallpapersFlow(): Flow<List<WallpaperEntity>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpapers(wallpapers: List<WallpaperEntity>)

    @Query("DELETE FROM r_wallpapers WHERE liked = 1")
    suspend fun deleteAllLikedWallpapers()

    @Query("DELETE FROM r_wallpapers WHERE isUsed = 1")
    suspend fun deleteAllUsedWallpapers()

    @Query("SELECT * FROM r_wallpapers WHERE id = :id LIMIT 1")
    suspend fun getWallpaperById(id: String): WallpaperEntity?
}