package com.ads.admob.helper.banner.factory.max

import android.content.Context
import com.ads.admob.listener.BannerAdCallBack



interface MaxBannerFactory {
    fun requestBannerAd(
        context: Context,
        adId: String,
        adCallback: BannerAdCallBack
    )

    companion object {
        @JvmStatic
        fun getInstance(): MaxBannerFactory = MaxBannerFactoryImpl()
    }
}