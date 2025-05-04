package com.afica.wallpaper.component.main.ui.historypager.wallpapertab

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.history.LoadHistoryDoubleUseCase
import com.afica.wallpaper.domain.usecase.history.LoadHistoryWallpapersUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class HistoryWallpaperTabViewModel @Inject constructor(
    private val loadData: LoadHistoryWallpapersUseCase,
    val updateData: UpdateWallpaperUseCase
): BaseViewModel() {
    private val _wallpapers = MutableLiveData<List<WallpaperModel>>()
val wallpapers: LiveData<List<WallpaperModel>> get() = _wallpapers

init {
    loadAllWallpapers()
}

fun loadAllWallpapers() {
    viewModelScope.launch {
        loadData.execute(UseCaseFlow.Param()).collect { wallpapers ->
            _wallpapers.value = wallpapers
        }
    }
}

fun updateDoubleWallpapers(deletedItems: List<WallpaperModel>) {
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