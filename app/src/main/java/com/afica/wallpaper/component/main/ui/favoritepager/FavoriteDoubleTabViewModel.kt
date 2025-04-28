package com.afica.wallpaper.component.main.ui.favoritepager

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavoriteDoubleTabViewModel @Inject constructor(
    private val loadData: LoadFavoriteDoubleUseCase,
): BaseViewModel() {

    private val _doubleWallpapers = MutableLiveData<List<DoubleWallpaperModel>>()
    val doubleWallpapers: LiveData<List<DoubleWallpaperModel>> get() = _doubleWallpapers

    init {
        loadAllFavoriteDoubleWallpapers()
    }

    private fun loadAllFavoriteDoubleWallpapers() {
        viewModelScope.launch {
            loadData.execute(UseCaseFlow.Param()).collect { wallpapers ->
                _doubleWallpapers.value = wallpapers
            }
        }
    }
}