package com.afica.wallpaper.utils.ads

import android.app.Activity
import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.ads.admob.data.ContentAd
import com.ads.admob.helper.interstitial.InterstitialAdConfig
import com.ads.admob.helper.interstitial.test.InterstitialAdsHelper

import com.ads.admob.listener.InterstitialAdRequestCallBack
import com.ads.admob.listener.InterstitialAdShowCallBack
import com.afica.wallpaper.utils.Logger

import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.LoadAdError

object InterAdsUtils {

    fun loadInterAds(context: Context, idAds: String, adPlacement: String, isEnable: Boolean) {
        InterstitialAdsHelper.getInstance(context, adPlacement).setInterstitialAdConfig(
            InterstitialAdConfig(
                idAds = idAds,
                canShowAds = isEnable,
                canReloadAds = false,
                adPlacement = adPlacement
            )
        )
        loadInter(context, adPlacement)
    }


    fun showInterAds(context: Context, activity: Activity, lifecycleOwner: LifecycleOwner, adPlacement: String, isReloadWhenClose: Boolean, action: () -> Unit) {
        InterstitialAdsHelper.getInstance(context, adPlacement)
            .forceShowInterstitial(activity, lifecycleOwner, object : InterstitialAdShowCallBack {
                override fun onNextAction() {
                }

                override fun onAdClose() {
                    checkReloadInter(activity, adPlacement, isReloadWhenClose)
                    action.invoke()
                }

                override fun onInterstitialShow() {
                    Logger.e("InterAds: onInterstitialShow $adPlacement")
                }

                override fun onAdClicked() {
                }

                override fun onAdImpression() {
                }

                override fun onAdFailedToShow(adError: AdError) {
                    checkReloadInter(activity, adPlacement, isReloadWhenClose)
                    action.invoke()
                }

            })
    }

    private fun loadInter(context: Context, adPlacement: String) {
        InterstitialAdsHelper.getInstance(context, adPlacement).requestInterAds(context, object : InterstitialAdRequestCallBack {
            override fun onAdLoaded(data: ContentAd) {
                Logger.e("$adPlacement : onAdLoaded")
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                Logger.e("$adPlacement : onAdFailedToLoad: ${loadAdError.message}")
            }

        })
    }

    private fun checkReloadInter(context: Context, adPlacement: String, isReloadWhenClose: Boolean) {
        if (isReloadWhenClose) {
            loadInter(context, adPlacement)
        }
    }
}

//	Ở View gọi
//Load : InterAdsUtils.loadInterAds(
//this@HomeActivity,
//BuildConfig.inter_function,
//AdPlacement.INTER_FUNCTION,
//firebaseConfigManager.adConfig.enableInterFunction
//)
//Show: InterAdsUtils.showInterAds(this, this, AdPlacement.INTER_FUNCTION, true, action={})

//	Ở View gọi
//Load : InterAdsUtils.loadInterAds(
//this@HomeActivity,
//BuildConfig.inter_function,
//AdPlacement.INTER_FUNCTION,
//firebaseConfigManager.adConfig.enableInterFunction
//)
//Show: InterAdsUtils.showInterAds(this, this, AdPlacement.INTER_FUNCTION, true, action={})
//Lưu ý, các inter phân biệt với nhau bằng AdPlacement.
