package com.afica.wallpaper.domain.usecase.togglelike

import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.data.local.mappers.toEntity
import com.afica.wallpaper.data.repository.AppRepository
import javax.inject.Inject

class ToggleLikeWallpaperUseCase @Inject constructor(
    private val repository: AppRepository
) {
    suspend fun execute(model: WallpaperModel) {
        val existing = repository.getWallpaperById(model.id)

        if (existing != null) {
            // Nếu đã tồn tại → update liked
            val updated = existing.copy(liked = model.liked, isUsed = model.isUsed)
            repository.updateWallpaper(updated)
        } else {

            repository.insertWallpaper(model.toEntity())
        }
    }
}