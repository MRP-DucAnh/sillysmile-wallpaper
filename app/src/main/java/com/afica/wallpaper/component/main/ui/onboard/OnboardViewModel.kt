package com.afica.wallpaper.component.main.ui.onboard

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.base.viewmodel.SingleLiveEvent
import com.afica.wallpaper.domain.usecase.GetListOnBoardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class OnboardViewModel@Inject constructor(
    private val getListOnBoardingUseCase: GetListOnBoardingUseCase) :BaseViewModel() {
    private val _currentOnboardScreenLive = MutableLiveData(0)
    val currentOnboardScreenLive: LiveData<Int> = _currentOnboardScreenLive
    val currentOnboard: Int get() = _currentOnboardScreenLive.value ?: 0
    fun setCurrent(position: Int) {
        _currentOnboardScreenLive.value = position
    }

    val listOnBoardingLiveData = SingleLiveEvent<List<OnBoarding>>()

    fun getListOnBoarding() {
        viewModelScope.launch {
            val listOnBoarding=  getListOnBoardingUseCase.execute(GetListOnBoardingUseCase.Param())
            listOnBoardingLiveData.postValue(listOnBoarding)
        }
    }
}