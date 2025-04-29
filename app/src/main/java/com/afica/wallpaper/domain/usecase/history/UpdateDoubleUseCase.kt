package com.afica.wallpaper.domain.usecase.history

import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.mappers.toEntity
import com.afica.wallpaper.data.repository.AppRepository
import javax.inject.Inject

class UpdateDoubleUseCase @Inject constructor(
    private val repository: AppRepository
) {
    suspend fun execute(model: DoubleWallpaperModel) {
        val existing = repository.getDoubleWallpaperById(model.id)

        if (existing != null) {
            // Nếu đã tồn tại → update liked
            val updated = existing.copy(liked = model.liked, isUsed = model.isUsed)
            repository.updateDoubleWallpaper(updated)
        } else {

            repository.insertDoubleWallpaper(model.toEntity())
        }
    }
}