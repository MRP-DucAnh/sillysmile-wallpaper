package com.afica.wallpaper.component.main.ui.viewdoblewallpaper

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ViewDoubleWallpaperViewModel  @Inject constructor(): BaseViewModel() {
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


}