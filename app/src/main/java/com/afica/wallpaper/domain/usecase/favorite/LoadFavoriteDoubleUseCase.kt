package com.afica.wallpaper.domain.usecase.favorite

import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.domain.usecase.UseCase
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoadFavoriteDoubleUseCase  @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<UseCaseFlow.Param, List<DoubleWallpaperModel>>() {

    override fun execute(param: Param): Flow<List<DoubleWallpaperModel>> {
        return repository.getLikedDoubleWallpapersFlow()
    }


}