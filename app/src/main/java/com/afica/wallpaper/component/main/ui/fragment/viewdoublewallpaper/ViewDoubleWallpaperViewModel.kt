package com.afica.wallpaper.component.main.ui.fragment.viewdoublewallpaper

import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ViewDoubleWallpaperViewModel  @Inject constructor(): BaseViewModel() {
    val isSetLockScreenLiveData :MutableLiveData<Boolean> = MutableLiveData(true)
    val isSetHomeScreenLiveData :MutableLiveData<Boolean> = MutableLiveData(true)

    fun toggleLockScreen(){
        isSetLockScreenLiveData.value = !isSetLockScreenLiveData.value!!
    }

    fun toggleHomeScreen(){
        isSetHomeScreenLiveData.value = !isSetHomeScreenLiveData.value!!
    }


}