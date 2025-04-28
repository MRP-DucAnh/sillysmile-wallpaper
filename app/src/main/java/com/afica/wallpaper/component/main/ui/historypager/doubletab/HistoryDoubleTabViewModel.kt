package com.afica.wallpaper.component.main.ui.historypager.doubletab

import androidx.lifecycle.ViewModel
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import com.afica.wallpaper.domain.usecase.history.LoadHistoryDoubleUseCase
import javax.inject.Inject

class HistoryDoubleTabViewModel @Inject constructor(
    private val loadData: LoadHistoryDoubleUseCase,
): BaseViewModel() {
}