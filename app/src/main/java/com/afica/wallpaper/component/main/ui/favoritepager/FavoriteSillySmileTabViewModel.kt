package com.afica.wallpaper.component.main.ui.favoritepager

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteSillySmileUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavoriteSillySmileTabViewModel  @Inject constructor(
    private val loadData: LoadFavoriteSillySmileUseCase,
): BaseViewModel() {

    private val _sillySmiles = MutableLiveData<List<LiveWallpaperModel>>()
    val sillySmiles: LiveData<List<LiveWallpaperModel>> get() = _sillySmiles

    init {
        loadAllSillySmiles()
    }

    private fun loadAllSillySmiles() {
        viewModelScope.launch {
            loadData.execute(UseCaseFlow.Param()).collect { wallpapers ->
                _sillySmiles.value = wallpapers
            }
        }
    }
}