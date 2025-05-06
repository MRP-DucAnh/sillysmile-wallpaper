package com.afica.wallpaper.domain.usecase

import com.afica.wallpaper.R
import com.afica.wallpaper.component.main.ui.onboard.OnBoarding
import javax.inject.Inject

class GetListOnBoardingUseCase @Inject constructor() :
    UseCase<GetListOnBoardingUseCase.Param, List<OnBoarding>>() {

    open class Param : UseCase.Param()

    override suspend fun execute(param: Param): List<OnBoarding> = listOf(
        OnBoarding(
            R.drawable.onboard_top_img_1
        ), OnBoarding(
            R.drawable.onboard_top_img_2
        ),
//        OnBoarding(0
//
//        ),
        OnBoarding(
            R.drawable.onboard_top_img_3
        )
    )
}