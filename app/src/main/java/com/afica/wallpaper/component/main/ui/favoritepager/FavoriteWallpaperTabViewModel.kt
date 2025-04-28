package com.afica.wallpaper.component.main.ui.favoritepager

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteWallpapersUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavoriteWallpaperTabViewModel  @Inject constructor(
    private val loadData: LoadFavoriteWallpapersUseCase,
): BaseViewModel() {
    private val _wallpapers = MutableLiveData<List<WallpaperModel>>()
    val wallpapers: LiveData<List<WallpaperModel>> get() = _wallpapers

    init {
        loadAllWallpapers()
    }

    private fun loadAllWallpapers() {
        viewModelScope.launch {
            loadData.execute(UseCaseFlow.Param()).collect { wallpapers ->
                _wallpapers.value = wallpapers
            }
        }
    }
}