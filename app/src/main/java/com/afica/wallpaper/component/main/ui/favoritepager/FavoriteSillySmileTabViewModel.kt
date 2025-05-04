package com.afica.wallpaper.component.main.ui.favoritepager

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteSillySmileUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateDoubleUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateLiveWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class FavoriteSillySmileTabViewModel  @Inject constructor(
    private val loadData: LoadFavoriteSillySmileUseCase,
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
            item.liked = false
        }

        viewModelScope.launch {
            deletedItems.forEach { item ->
                updateData.execute(item)
            }

        }

    }
}