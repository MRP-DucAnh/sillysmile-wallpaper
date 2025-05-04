package com.afica.wallpaper.component.main.ui.preview

import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteWallpapersUseCase
import com.afica.wallpaper.domain.usecase.history.LoadHistoryWallpapersUseCase
import com.afica.wallpaper.domain.usecase.loadall.LoadAllWallpaperUseCase
import com.afica.wallpaper.domain.usecase.togglelike.ToggleLikeWallpaperUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PreviewWallpaperViewModel  @Inject constructor(

    val updateData: UpdateWallpaperUseCase

) : BaseViewModel() {
    private val _setWallpaperEvent = MutableSharedFlow<Int>()
    val setWallpaperEvent = _setWallpaperEvent.asSharedFlow()

    suspend fun setWallpaper(type: Int) {
        _setWallpaperEvent.emit(type)
    }

    fun updateWallpapers(deletedItems: List<WallpaperModel>) {
        deletedItems.forEach { item ->
            item.isUsed = true
        }

        viewModelScope.launch {
            deletedItems.forEach { item ->
                updateData.execute(item)
            }

        }

    }

}