package com.afica.wallpaper.component.main.ui.viewdoblewallpaper

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.domain.usecase.togglelike.ToggleLikeDoubleWallpaperUseCase
import com.afica.wallpaper.domain.usecase.update.UpdateDoubleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ViewDoubleWallpaperViewModel  @Inject constructor(
    private val toggleLikeUseCase: ToggleLikeDoubleWallpaperUseCase,
    val updateData: UpdateDoubleUseCase,
): BaseViewModel() {
    val isSetLockScreenLiveData : MutableLiveData<Boolean> = MutableLiveData(true)
    val isSetHomeScreenLiveData : MutableLiveData<Boolean> = MutableLiveData(true)

    private val _wallpaperApplyStatus =
        MutableLiveData<Pair<Boolean, Boolean>>() // Pair<LockSuccess, HomeSuccess>
    val wallpaperApplyStatus: LiveData<Pair<Boolean, Boolean>> = _wallpaperApplyStatus

    fun updateWallpaperStatus(lockSuccess: Boolean, homeSuccess: Boolean) {
        _wallpaperApplyStatus.value = Pair(lockSuccess, homeSuccess)
    }

    fun toggleLockScreen(){
        isSetLockScreenLiveData.value = !isSetLockScreenLiveData.value!!
    }

    fun toggleHomeScreen(){
        isSetHomeScreenLiveData.value = !isSetHomeScreenLiveData.value!!
    }

    fun toggleLike(model: DoubleWallpaperModel) {
        viewModelScope.launch {
            toggleLikeUseCase.execute(model)
        }
    }

    fun updateDoubleWallpapers(deletedItems: List<DoubleWallpaperModel>) {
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