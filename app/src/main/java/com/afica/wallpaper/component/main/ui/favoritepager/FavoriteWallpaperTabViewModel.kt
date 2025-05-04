package com.afica.wallpaper.component.main.ui.favoritepager

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteWallpapersUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateLiveWallpaperUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class FavoriteWallpaperTabViewModel  @Inject constructor(
    private val loadData: LoadFavoriteWallpapersUseCase,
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
            item.liked = false
        }

        viewModelScope.launch {
            deletedItems.forEach { item ->
                updateData.execute(item)
            }

        }

    }
}