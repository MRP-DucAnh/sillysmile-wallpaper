package com.afica.wallpaper.component.main.ui.seemoredouble

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.domain.usecase.loadall.LoadAllDoubleUseCase
import com.afica.wallpaper.domain.usecase.loaddatahome.LoadHomeDoubleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeeMoreDoubleViewModel @Inject constructor(
    private val loadDoubleData: LoadAllDoubleUseCase,
) : BaseViewModel() {

    private val _doubleWallpapers = MutableLiveData<List<DoubleWallpaperModel>>()
    val doubleWallpapers: LiveData<List<DoubleWallpaperModel>> get() = _doubleWallpapers

    fun loadDoubleWallpaperFromAssets(context: Context) {
        viewModelScope.launch {
        loadDoubleData.execute(LoadAllDoubleUseCase.Params(context)).collect { wallpapers ->
            _doubleWallpapers.value = wallpapers
        }
        }
    }

}