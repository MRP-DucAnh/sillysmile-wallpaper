package com.afica.wallpaper.component.main.ui.favoritepager

import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import javax.inject.Inject

class FavoriteDoubleTabViewModel @Inject constructor(
    private val loadData: LoadFavoriteDoubleUseCase,
): BaseViewModel() {
}