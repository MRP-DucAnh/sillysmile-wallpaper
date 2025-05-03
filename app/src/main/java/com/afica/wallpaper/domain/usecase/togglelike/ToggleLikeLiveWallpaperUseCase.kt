package com.afica.wallpaper.domain.usecase.togglelike

import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.local.mappers.toEntity
import com.afica.wallpaper.data.mappers.toEntity
import com.afica.wallpaper.data.repository.AppRepository
import javax.inject.Inject

class ToggleLikeLiveWallpaperUseCase @Inject constructor(
    private val repository: AppRepository
) {
    suspend fun execute(model: LiveWallpaperModel) {
        val existing = repository.getLiveWallpaperById(model.id)

        if (existing != null) {
            // Nếu đã tồn tại → update liked
            val updated = existing.copy(liked = model.liked)
            repository.updateLiveWallpaper(updated)
        } else {

            repository.insertLiveWallpaper(model.toEntity())
        }
    }
}
