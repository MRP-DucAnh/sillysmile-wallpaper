package com.afica.wallpaper.domain.usecase.favorite

import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.local.mappers.toModel
import com.afica.wallpaper.data.repository.AppRepository

import com.afica.wallpaper.domain.usecase.UseCaseFlow

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LoadFavoriteSillySmileUseCase @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<UseCaseFlow.Param, List<LiveWallpaperModel>>() {

    override fun execute(param: Param): Flow<List<LiveWallpaperModel>> {
        return repository.getLikedLiveWallpapersFlow()
            .map { list -> list.map { it.toModel() } }
    }
}
