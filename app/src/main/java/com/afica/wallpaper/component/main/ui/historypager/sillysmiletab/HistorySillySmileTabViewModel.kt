package com.afica.wallpaper.component.main.ui.historypager.sillysmiletab

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.history.LoadHistoryDoubleUseCase
import com.afica.wallpaper.domain.usecase.history.LoadHistorySillySmileUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateLiveWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class HistorySillySmileTabViewModel @Inject constructor(
    private val loadData: LoadHistorySillySmileUseCase,
    val updateData: UpdateLiveWallpaperUseCase,
): BaseViewModel() {
    private val _sillySmiles = MutableLiveData<List<LiveWallpaperModel>>()
    val sillySmiles: LiveData<List<LiveWallpaperModel>> get() = _sillySmiles

    init {
        loadAllSillySmiles()
    }

    fun loadAllSillySmiles() {
        viewModelScope.launch {
            loadData.execute(UseCaseFlow.Param()).collect { wallpapers ->
                _sillySmiles.value = wallpapers
            }
        }
    }

    fun updateDoubleWallpapers(deletedItems: List<LiveWallpaperModel>) {
        deletedItems.forEach { item ->
            item.isUsed = false
        }

        viewModelScope.launch {
            deletedItems.forEach { item ->
                updateData.execute(item)
            }

        }

    }
}
