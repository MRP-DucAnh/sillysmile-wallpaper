package com.afica.wallpaper.component.main.ui.historypager.wallpapertab

import androidx.lifecycle.ViewModel
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.domain.usecase.history.LoadHistoryDoubleUseCase
import com.afica.wallpaper.domain.usecase.history.LoadHistoryWallpapersUseCase
import javax.inject.Inject

class HistoryWallpaperTabViewModel @Inject constructor(
    private val loadData: LoadHistoryWallpapersUseCase,
): BaseViewModel() {
}