package com.afica.wallpaper.component.main.ui.fragment.viewwallpaper

import android.content.Context
import android.content.res.AssetManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.domain.usecase.loadall.LoadAllWallpaperUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class ViewWallpaperViewModel @Inject constructor(
    private val loadData: LoadAllWallpaperUseCase,
): BaseViewModel() {
    private val _wallpapers = MutableLiveData<List<WallpaperModel>>()
    val wallpapers: LiveData<List<WallpaperModel>> get() = _wallpapers

    fun loadDataFromAssets(context: Context) {
        viewModelScope.launch {
            loadData.execute(LoadAllWallpaperUseCase.Params(context)).collect { wallpapers ->
                _wallpapers.value = wallpapers
            }
        }
    }
}