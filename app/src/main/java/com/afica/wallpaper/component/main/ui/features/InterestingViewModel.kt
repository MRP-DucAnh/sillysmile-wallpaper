package com.afica.wallpaper.component.main.ui.features

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.R
import com.afica.wallpaper.base.viewmodel.BaseViewModel


import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
@HiltViewModel
class InterestingViewModel  @Inject constructor(
    @ApplicationContext private val context: Context,
) : BaseViewModel() {
    private val _items = MutableLiveData<List<InterestingFeature>>()
    val items: LiveData<List<InterestingFeature>> get() = _items

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val items = mutableListOf(
            InterestingFeature(1, R.string.feature_title_1, R.string.feature_des_1),
            InterestingFeature(2, R.string.feature_title_2, R.string.feature_des_2),
            InterestingFeature(3, R.string.feature_title_3, R.string.feature_des_3),
        )

        _items.value = items
    }




}