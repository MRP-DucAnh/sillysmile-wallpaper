package com.afica.wallpaper.component.main.ui.favoritepager

import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteDoubleUseCase
import com.afica.wallpaper.domain.usecase.favorite.LoadFavoriteSillySmileUseCase
import javax.inject.Inject

class FavoriteSillySmileTabViewModel  @Inject constructor(
    private val loadData: LoadFavoriteSillySmileUseCase,
): BaseViewModel() {
}