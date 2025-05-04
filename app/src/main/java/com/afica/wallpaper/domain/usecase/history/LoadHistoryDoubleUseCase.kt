package com.afica.wallpaper.domain.usecase.history

import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoadHistoryDoubleUseCase @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<UseCaseFlow.Param, List<DoubleWallpaperModel>>() {

    override fun execute(param: Param): Flow<List<DoubleWallpaperModel>> {
        return repository.getUsedDoubleWallpapersFlow()
    }


}