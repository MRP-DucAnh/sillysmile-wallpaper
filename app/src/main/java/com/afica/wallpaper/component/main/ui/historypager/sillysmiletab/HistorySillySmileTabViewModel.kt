package com.afica.wallpaper.component.main.ui.historypager.sillysmiletab

import androidx.lifecycle.ViewModel
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.domain.usecase.history.LoadHistoryDoubleUseCase
import com.afica.wallpaper.domain.usecase.history.LoadHistorySillySmileUseCase
import javax.inject.Inject

class HistorySillySmileTabViewModel @Inject constructor(
    private val loadData: LoadHistorySillySmileUseCase,
): BaseViewModel() {
}