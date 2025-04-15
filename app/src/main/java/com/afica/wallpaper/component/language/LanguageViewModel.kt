package com.afica.wallpaper.component.language

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.domain.layer.LanguageModel
import com.afica.wallpaper.domain.usecase.GetListLanguageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getListLanguageUseCase: GetListLanguageUseCase
) : BaseViewModel() {
    val listLanguageLive = MutableLiveData<List<LanguageModel>>()
    var listLanguage: List<LanguageModel>? = null

    fun loadListLanguage() {
        viewModelScope.launch {
            listLanguageLive.value = getListLanguageUseCase.execute(GetListLanguageUseCase.Param())
        }
    }

    fun search(text: String) {
        listLanguageLive.postValue(listLanguage?.filter {
            context.resources.getString(it.nameRes).lowercase().startsWith(text.lowercase())
        })
    }
}