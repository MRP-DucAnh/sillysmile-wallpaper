package com.afica.wallpaper.domain.usecase.history

import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.data.local.mappers.toModel
import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LoadHistoryWallpapersUseCase @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<UseCaseFlow.Param, List<WallpaperModel>>() {

    override fun execute(param: Param): Flow<List<WallpaperModel>> {
        return repository.getLikedWallpapersFlow()
            .map { list -> list.map { it.toModel() } }
    }
}