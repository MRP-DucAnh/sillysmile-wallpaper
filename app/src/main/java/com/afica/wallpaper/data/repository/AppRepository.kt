package com.afica.wallpaper.data.repository

import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.local.dao.DoubleWallpaperDao
import com.afica.wallpaper.data.local.dao.LiveWallpaperDao
import com.afica.wallpaper.data.local.dao.WallpaperDao
import com.afica.wallpaper.data.local.entities.DoubleWallpaperEntity
import com.afica.wallpaper.data.local.entities.LiveWallpaperEntity
import com.afica.wallpaper.data.local.entities.WallpaperEntity
import com.afica.wallpaper.data.mappers.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppRepository(
    private val wallpaperDao: WallpaperDao,
    private val liveWallpaperDao: LiveWallpaperDao,
    private val doubleWallpaperDao: DoubleWallpaperDao
) {

    // ========== Wallpaper ==========
    suspend fun insertWallpaper(wallpaper: WallpaperEntity) = wallpaperDao.insertWallpaper(wallpaper)

    suspend fun updateWallpaper(wallpaper: WallpaperEntity) = wallpaperDao.updateWallpaper(wallpaper)

    suspend fun deleteWallpaper(wallpaper: WallpaperEntity) = wallpaperDao.deleteWallpaper(wallpaper)

    suspend fun getLikedWallpapers(): List<WallpaperEntity> = wallpaperDao.getLikedWallpapers()
    fun getLikedWallpapersFlow(): Flow<List<WallpaperEntity>> = wallpaperDao.getLikedWallpapersFlow()

    fun getAllWallpapersFlow(): Flow<List<WallpaperEntity>> = wallpaperDao.getAllWallpapersFlow()

    suspend fun getUsedWallpapers(): List<WallpaperEntity> = wallpaperDao.getUsedWallpapers()

    fun getUsedWallpapersFlow(): Flow<List<WallpaperEntity>> = wallpaperDao.getUsedWallpapersFlow()


    suspend fun insertWallpapers(wallpapers: List<WallpaperEntity>) = wallpaperDao.insertWallpapers(wallpapers)

    suspend fun deleteAllLikedWallpapers() = wallpaperDao.deleteAllLikedWallpapers()

    suspend fun deleteAllUsedWallpapers() = wallpaperDao.deleteAllUsedWallpapers()

    suspend fun getWallpaperById(id: String): WallpaperEntity? = wallpaperDao.getWallpaperById(id)

    // ========== Live Wallpaper ==========
    suspend fun insertLiveWallpaper(liveWallpaper: LiveWallpaperEntity) = liveWallpaperDao.insertLiveWallpaper(liveWallpaper)

    suspend fun updateLiveWallpaper(liveWallpaper: LiveWallpaperEntity) = liveWallpaperDao.updateLiveWallpaper(liveWallpaper)

    suspend fun deleteLiveWallpaper(liveWallpaper: LiveWallpaperEntity) = liveWallpaperDao.deleteLiveWallpaper(liveWallpaper)

    suspend fun getLikedLiveWallpapers(): List<LiveWallpaperEntity> = liveWallpaperDao.getLikedLiveWallpapers()

    fun getLikedLiveWallpapersFlow(): Flow<List<LiveWallpaperEntity>> = liveWallpaperDao.getLikedLiveWallpapersFlow()

    fun getUsedLiveWallpapersFlow(): Flow<List<LiveWallpaperEntity>> = liveWallpaperDao.getUsedLiveWallpapersFlow()


    fun getAllLiveWallpapersFlow(): Flow<List<LiveWallpaperEntity>> = liveWallpaperDao.getAllLiveWallpapersFlow()


    suspend fun getUsedLiveWallpapers(): List<LiveWallpaperEntity> = liveWallpaperDao.getUsedLiveWallpapers()

    suspend fun insertLiveWallpapers(liveWallpapers: List<LiveWallpaperEntity>) = liveWallpaperDao.insertLiveWallpapers(liveWallpapers)

    suspend fun deleteAllLikedLiveWallpapers() = liveWallpaperDao.deleteAllLikedLiveWallpapers()

    suspend fun deleteAllUsedLiveWallpapers() = liveWallpaperDao.deleteAllUsedLiveWallpapers()

    suspend fun getLiveWallpaperById(id: String): LiveWallpaperEntity? = liveWallpaperDao.getLiveWallpaperById(id)

    // ========== Double Wallpaper ==========
    suspend fun insertDoubleWallpaper(doubleWallpaper: DoubleWallpaperEntity) = doubleWallpaperDao.insertDoubleWallpaper(doubleWallpaper)

    suspend fun updateDoubleWallpaper(doubleWallpaper: DoubleWallpaperEntity) = doubleWallpaperDao.updateDoubleWallpaper(doubleWallpaper)

    suspend fun deleteDoubleWallpaper(doubleWallpaper: DoubleWallpaperEntity) = doubleWallpaperDao.deleteDoubleWallpaper(doubleWallpaper)

    fun getLikedDoubleWallpapersFlow():  Flow<List<DoubleWallpaperModel>> = doubleWallpaperDao.getLikedDoubleWallpapersFlow().map {
        entityList -> entityList.map { it.toModel() }
    }

    fun getUsedDoubleWallpapersFlow():  Flow<List<DoubleWallpaperModel>> = doubleWallpaperDao.getUsedDoubleWallpapersFlow().map {
            entityList -> entityList.map { it.toModel() }
    }

    fun getAllDoubleWallpapersFlow():  Flow<List<DoubleWallpaperModel>> = doubleWallpaperDao.getAllDoubleWallpapersFlow().map {
            entityList -> entityList.map { it.toModel() }
    }

    suspend fun getUsedDoubleWallpapers(): List<DoubleWallpaperEntity> = doubleWallpaperDao.getUsedDoubleWallpapers()

    suspend fun insertDoubleWallpapers(doubleWallpapers: List<DoubleWallpaperEntity>) = doubleWallpaperDao.insertDoubleWallpapers(doubleWallpapers)

    suspend fun deleteAllLikedDoubleWallpapers() = doubleWallpaperDao.deleteAllLikedDoubleWallpapers()

    suspend fun deleteAllUsedDoubleWallpapers() = doubleWallpaperDao.deleteAllUsedDoubleWallpapers()

    suspend fun getDoubleWallpaperById(id: String): DoubleWallpaperEntity? = doubleWallpaperDao.getDoubleWallpaperById(id)
}
