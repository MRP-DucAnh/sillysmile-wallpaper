package com.afica.wallpaper.component.main.ui.favoritepager

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import com.afica.wallpaper.domain.usecase.history.UpdateDoubleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteDoubleTabViewModel @Inject constructor(
    private val loadData: LoadFavoriteDoubleUseCase,
    val updateData: UpdateDoubleUseCase,

    ) : BaseViewModel() {

    private val _doubleWallpapers = MutableLiveData<List<DoubleWallpaperModel>>()
    val doubleWallpapers: LiveData<List<DoubleWallpaperModel>> get() = _doubleWallpapers

    init {
        loadAllFavoriteDoubleWallpapers()
    }

    fun loadAllFavoriteDoubleWallpapers() {
        viewModelScope.launch {
            loadData.execute(UseCaseFlow.Param()).collect { wallpapers ->
                _doubleWallpapers.value = wallpapers
            }
        }
    }

    fun updateDoubleWallpapers(deletedItems: List<DoubleWallpaperModel>) {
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