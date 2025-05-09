package com.ads.admob.admob

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.annotation.IntDef
import androidx.core.os.bundleOf
import com.ads.admob.config.AdConfig
import com.ads.admob.config.NetworkProvider
import com.ads.admob.data.ContentAd
import com.ads.admob.event.AppsFlyerTrackingManager
import com.ads.admob.event.FacebookTrackingManager
import com.ads.admob.event.FirebaseTrackingManager
import com.ads.admob.helper.adnative.factory.admob.AdmobNativeFactory
import com.ads.admob.helper.adnative.factory.max.MaxNativeFactory
import com.ads.admob.helper.banner.factory.admob.AdmobBannerFactory
import com.ads.admob.helper.banner.factory.max.MaxBannerFactory
import com.ads.admob.helper.interstitial.factory.admob.AdmobInterstitialAdFactory
import com.ads.admob.helper.interstitial.factory.max.MaxInterstitialAdFactory
import com.ads.admob.helper.reward.factory.admob.AdmobRewardAdFactory
import com.ads.admob.helper.reward.factory.max.MaxRewardAdFactory
import com.ads.admob.idToNetworkProvider
import com.ads.admob.listener.BannerAdCallBack
import com.ads.admob.listener.InterstitialAdCallback
import com.ads.admob.listener.NativeAdCallback
import com.ads.admob.listener.RewardAdCallBack
import com.applovin.sdk.AppLovinPrivacySettings
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdapterResponseInfo
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.initialization.InitializationStatus
import com.google.android.gms.ads.rewarded.RewardItem
import com.ironsource.mediationsdk.IronSource
import com.mbridge.msdk.MBridgeConstans
import com.mbridge.msdk.out.MBridgeSDKFactory
import com.unity3d.ads.metadata.MetaData
import com.vungle.ads.VunglePrivacySettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdmobFactoryImpl : AdmobFactory {

    private lateinit var adConfig: AdConfig
    private val TAG = AdmobFactoryImpl::class.simpleName
    private var isCancelRequestAndShowAllAds = false
    private var previousAdCloseTime = 0L

    override fun initAdmob(
        context: Application,
        adConfig: AdConfig
    ) {
        this.adConfig = adConfig
        CoroutineScope(Dispatchers.IO).launch {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val processName = Application.getProcessName()
                val packageName = context.packageName
                if (packageName != processName) {
                    WebView.setDataDirectorySuffix(processName)
                }
            }
            try {
                FirebaseTrackingManager.initialize(context)
            } catch (_: Exception) {
            }
            try {
                FacebookTrackingManager.initialize(context)
            } catch (_: Exception) {
            }
            try {
                AppsFlyerTrackingManager.initialize(context)
            } catch (_: Exception) {
            }
            when (this@AdmobFactoryImpl.adConfig.provider) {
                NetworkProvider.ADMOB -> {
                    MobileAds.initialize(context) { initializationStatus: InitializationStatus ->
                        val statusMap = initializationStatus.adapterStatusMap
                        for (adapterClass in statusMap.keys) {
                            val status = statusMap[adapterClass]
                            Log.d(
                                TAG, String.format(
                                    "Adapter name: %s, Description: %s, Latency: %d",
                                    adapterClass, status!!.description, status.latency
                                )
                            )
                        }
                    }
                    MobileAds.setRequestConfiguration(
                        RequestConfiguration.Builder().setTestDeviceIds(adConfig.listDevices)
                            .build()
                    )
                }

                NetworkProvider.MAX -> {
                    //Sdk Applovin
                }

                NetworkProvider.MIX -> {
                    MobileAds.initialize(context) { initializationStatus: InitializationStatus ->
                        val statusMap = initializationStatus.adapterStatusMap
                        for (adapterClass in statusMap.keys) {
                            val status = statusMap[adapterClass]
                            Log.d(
                                TAG, String.format(
                                    "Adapter name: %s, Description: %s, Latency: %d",
                                    adapterClass, status!!.description, status.latency
                                )
                            )
                        }
                    }
                    MobileAds.setRequestConfiguration(
                        RequestConfiguration.Builder().setTestDeviceIds(adConfig.listDevices)
                            .build()
                    )

                }

            }
        }
        initMediation(context)
    }

    override fun cancelRequestAndShowAllAds() {
        isCancelRequestAndShowAllAds = true
    }

    override fun requestBannerAd(
        context: Context,
        adId: String,
        adPlacement: String,
        collapsibleGravity: String?,
        bannerInlineStyle: Int,
        useInlineAdaptive: Boolean,
        adCallback: BannerAdCallBack
    ) {
        if (isCancelRequestAndShowAllAds) {
            adCallback.onAdFailedToLoad(LoadAdError(99, "BannerAd cancel Request And Show All Ads", "", null, null))
            return
        }
        FirebaseTrackingManager.getInstance().logEvent("ad_banner_load")
        when (adId.idToNetworkProvider()) {
            NetworkProvider.ADMOB -> {
                AdmobBannerFactory.getInstance()
                    .requestBannerAd(
                        context,
                        adId,
                        adPlacement,
                        collapsibleGravity,
                        bannerInlineStyle,
                        useInlineAdaptive,
                        object : BannerAdCallBack {
                            override fun onAdLoaded(data: ContentAd) {
                                adCallback.onAdLoaded(data)
                                FirebaseTrackingManager.getInstance().logEvent("ad_banner_loaded")

                                if (data is ContentAd.AdmobAd.ApBannerAd) {
                                    data.adView.setOnPaidEventListener { adValue ->
                                        FirebaseTrackingManager.getInstance()
                                            .logEvent("ad_banner_paid", bundleOf().apply {
                                                putString("ad_platform", "admob")
                                                putString("ad_placement", adPlacement)
                                                putString("ad_unit_name", data.adView.adUnitId)
                                            })
                                        val loadedAdapterResponseInfo: AdapterResponseInfo? =
                                            data.adView.responseInfo?.loadedAdapterResponseInfo

                                        FacebookTrackingManager.getInstance().logPurchase(adValue.valueMicros / 1000000.0, adValue.currencyCode)
                                        AppsFlyerTrackingManager.getInstance().logRevenue(
                                            adValue.valueMicros / 1000000.0,
                                            adId,
                                            AppsFlyerTrackingManager.AdType.BANNER,
                                            adValue.currencyCode,
                                            adPlacement
                                        )

                                        FirebaseTrackingManager.getInstance().logEvent("ad_banner_paid", bundleOf().apply {
                                            putString("ad_platform", "ADMOB")
                                            putString("ad_placement", adPlacement)
                                            putString("ad_source", loadedAdapterResponseInfo?.adapterClassName)
                                            putString("ad_unit_name", adId)
                                        })

                                    }
                                }
                            }

                            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                adCallback.onAdFailedToLoad(loadAdError)
                                FirebaseTrackingManager.getInstance()
                                    .logEvent("ad_banner_load_failed")
                            }

                            override fun onAdClicked() {
                                adCallback.onAdClicked()
                                FirebaseTrackingManager.getInstance().logEvent("ad_banner_clicked")
                            }

                            override fun onAdImpression() {
                                adCallback.onAdImpression()
                                FirebaseTrackingManager.getInstance()
                                    .logEvent("ad_banner_impression")
                            }

                            override fun onAdFailedToShow(adError: AdError) {
                                adCallback.onAdFailedToShow(adError)
                                FirebaseTrackingManager.getInstance()
                                    .logEvent("ad_banner_show_fail")
                            }

                        }
                    )
            }

            NetworkProvider.MAX -> {
                MaxBannerFactory.getInstance()
                    .requestBannerAd(
                        context,
                        adId,
                        object : BannerAdCallBack {
                            override fun onAdLoaded(data: ContentAd) {
                                FirebaseTrackingManager.getInstance().logEvent("ad_banner_loaded")
                                adCallback.onAdLoaded(data)
                            }

                            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                adCallback.onAdFailedToLoad(loadAdError)
                                FirebaseTrackingManager.getInstance()
                                    .logEvent("ad_banner_load_failed")
                            }

                            override fun onAdClicked() {
                                adCallback.onAdClicked()
                                FirebaseTrackingManager.getInstance().logEvent("ad_banner_clicked")
                            }

                            override fun onAdImpression() {
                                adCallback.onAdImpression()
                                FirebaseTrackingManager.getInstance()
                                    .logEvent("ad_banner_impression")
                            }

                            override fun onAdFailedToShow(adError: AdError) {
                                adCallback.onAdFailedToShow(adError)
                                FirebaseTrackingManager.getInstance()
                                    .logEvent("ad_banner_show_failed")
                            }
                        }
                    )
            }
        }

    }

    override fun requestNativeAd(
        context: Context,
        adId: String,
        adPlacement: String,
        adCallback: NativeAdCallback
    ) {
        if (isCancelRequestAndShowAllAds) {
            adCallback.onAdFailedToLoad(LoadAdError(99, "ApNativeAd cancel Request And Show All Ads", "", null, null))
            return
        }
        FirebaseTrackingManager.getInstance().logEvent("ad_native_request")
        when (adId.idToNetworkProvider()) {
            NetworkProvider.ADMOB -> {
                AdmobNativeFactory.getInstance().requestNativeAd(context, adId, object : NativeAdCallback {
                    override fun populateNativeAd() {
                        adCallback.populateNativeAd()
                    }

                    override fun onAdLoaded(data: ContentAd) {
                        adCallback.onAdLoaded(data)
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_loaded")
                        if (data is ContentAd.AdmobAd.ApNativeAd) {
                            data.nativeAd.setOnPaidEventListener { adValue ->
                                val loadedAdapterResponseInfo: AdapterResponseInfo? = data.nativeAd.responseInfo?.loadedAdapterResponseInfo

                                FacebookTrackingManager.getInstance().logPurchase(adValue.valueMicros / 1000000.0, adValue.currencyCode)
                                AppsFlyerTrackingManager.getInstance().logRevenue(
                                    adValue.valueMicros / 1000000.0,
                                    adId,
                                    AppsFlyerTrackingManager.AdType.NATIVE,
                                    adValue.currencyCode,
                                    adPlacement
                                )
                                FirebaseTrackingManager.getInstance().logEvent("ad_native_paid", bundleOf().apply {
                                    putString("ad_platform", "ADMOB")
                                    putString("ad_placement", adPlacement)
                                    putString("ad_source", loadedAdapterResponseInfo?.adapterClassName)
                                    putString("ad_unit_name", adId)
                                })
                            }
                        }
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        adCallback.onAdFailedToLoad(loadAdError)
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_load_failed")
                    }

                    override fun onAdClicked() {
                        adCallback.onAdClicked()
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_clicked")
                    }

                    override fun onAdImpression() {
                        adCallback.onAdImpression()
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_impression")

                    }

                    override fun onAdFailedToShow(adError: AdError) {
                        adCallback.onAdFailedToShow(adError)
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_show_fail")
                    }

                })
            }

            NetworkProvider.MAX -> {
                MaxNativeFactory.getInstance().requestNativeAd(context, adId, object : NativeAdCallback {
                    override fun populateNativeAd() {
                        adCallback.populateNativeAd()
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_open")
                    }

                    override fun onAdLoaded(data: ContentAd) {
                        adCallback.onAdLoaded(data)
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_loaded")
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        adCallback.onAdFailedToLoad(loadAdError)
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_load_failed")
                    }

                    override fun onAdClicked() {
                        adCallback.onAdClicked()
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_clicked")
                    }

                    override fun onAdImpression() {
                        adCallback.onAdImpression()
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_impression")

                    }

                    override fun onAdFailedToShow(adError: AdError) {
                        adCallback.onAdFailedToShow(adError)
                        FirebaseTrackingManager.getInstance().logEvent("ad_native_show_fail")
                    }

                })
            }
        }
    }

    override fun populateNativeAdView(
        context: Context,
        nativeAd: ContentAd,
        nativeAdViewId: Int,
        adPlaceHolder: FrameLayout,
        containerShimmerLoading: ShimmerFrameLayout?,
        adCallback: NativeAdCallback
    ) {
        if (isCancelRequestAndShowAllAds) {
            adCallback.onAdFailedToLoad(LoadAdError(99, "ApNativeAd cancel Request And Show All Ads", "", null, null))
            return
        }
        FirebaseTrackingManager.getInstance().logEvent("ad_native_call_show")
        when (nativeAd) {
            is ContentAd.AdmobAd.ApNativeAd -> {
                AdmobNativeFactory.getInstance().populateNativeAdView(
                    context,
                    nativeAd.nativeAd,
                    nativeAdViewId,
                    adPlaceHolder,
                    containerShimmerLoading,
                    adCallback
                )
            }

            is ContentAd.MaxContentAd.ApNativeAd -> {
                MaxNativeFactory.getInstance().populateNativeAdView(
                    context,
                    nativeAd,
                    nativeAdViewId,
                    adPlaceHolder,
                    containerShimmerLoading,
                    adCallback
                )
            }

            else -> {
                adCallback.onAdFailedToShow(AdError(1999, "Ad Not support", ""))
            }
        }

    }

    override fun requestInterstitialAds(
        context: Context,
        adId: String,
        adPlacement: String,
        adCallback: InterstitialAdCallback
    ) {
        if (isCancelRequestAndShowAllAds) {
            adCallback.onAdFailedToLoad(LoadAdError(99, "ApInterstitialAd cancel Request And Show All Ads", "", null, null))
            return
        }
        FirebaseTrackingManager.getInstance().logEvent("ad_inter_request")
        when (adId.idToNetworkProvider()) {
            NetworkProvider.ADMOB -> {
                AdmobInterstitialAdFactory.getInstance()
                    .requestInterstitialAd(context, adId, adPlacement,object : InterstitialAdCallback {
                        override fun onNextAction() {
                            adCallback.onNextAction()
                        }

                        override fun onAdClose() {
                            adCallback.onAdClose()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_closed")
                        }

                        override fun onInterstitialShow() {
                            adCallback.onInterstitialShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_open")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_loaded")
                            if (data is ContentAd.AdmobAd.ApInterstitialAd) {
                                adCallback.onAdLoaded(data)
                                data.interstitialAd.setOnPaidEventListener { adValue ->
                                    FirebaseTrackingManager.getInstance().logEvent("ad_inter_paid")
                                    val loadedAdapterResponseInfo: AdapterResponseInfo? =
                                        data.interstitialAd.responseInfo.loadedAdapterResponseInfo

                                    FacebookTrackingManager.getInstance().logPurchase(adValue.valueMicros / 1000000.0, adValue.currencyCode)
                                    AppsFlyerTrackingManager.getInstance().logRevenue(
                                        adValue.valueMicros / 1000000.0,
                                        adId,
                                        AppsFlyerTrackingManager.AdType.INTERSTITIAL,
                                        adValue.currencyCode,
                                        adPlacement
                                    )
                                    FirebaseTrackingManager.getInstance().logEvent("ad_inter_paid", bundleOf().apply {
                                        putString("ad_platform", "ADMOB")
                                        putString("ad_placement", adPlacement)
                                        putString("ad_source", loadedAdapterResponseInfo?.adapterClassName)
                                        putString("ad_unit_name", adId)
                                    })
                                }
                            }
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_show_failed")
                        }

                    })
            }

            NetworkProvider.MAX -> {
                MaxInterstitialAdFactory.getInstance()
                    .requestInterstitialAd(context, adId, object : InterstitialAdCallback {
                        override fun onNextAction() {
                            adCallback.onNextAction()
                        }

                        override fun onAdClose() {
                            adCallback.onAdClose()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_closed")
                        }

                        override fun onInterstitialShow() {
                            adCallback.onInterstitialShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_open")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_loaded")
                            adCallback.onAdLoaded(data)
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_show_failed")
                        }

                    })
            }
        }
    }

    override fun showInterstitial(
        context: Context,
        interstitialAd: ContentAd?,
        adCallback: InterstitialAdCallback
    ) {
        if (isCancelRequestAndShowAllAds) {
            adCallback.onAdFailedToShow(AdError(99, "ApInterstitialAd cancel Request And Show All Ads", "", null))
            return
        }
        when (interstitialAd) {
            is ContentAd.AdmobAd.ApInterstitialAd -> {
                AdmobInterstitialAdFactory.getInstance()
                    .showInterstitial(context, interstitialAd.interstitialAd, object : InterstitialAdCallback {
                        override fun onNextAction() {
                            adCallback.onNextAction()
                        }

                        override fun onAdClose() {
                            previousAdCloseTime = System.currentTimeMillis()
                            adCallback.onAdClose()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_closed")
                        }

                        override fun onInterstitialShow() {
                            adCallback.onInterstitialShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_open")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_loaded")
                            adCallback.onAdLoaded(data)
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_show_failed")
                        }

                    })
            }

            is ContentAd.MaxContentAd.ApInterstitialAd -> {
                MaxInterstitialAdFactory.getInstance()
                    .showInterstitial(context, interstitialAd.interstitialAd, object : InterstitialAdCallback {
                        override fun onNextAction() {
                            adCallback.onNextAction()
                        }

                        override fun onAdClose() {
                            previousAdCloseTime = System.currentTimeMillis()
                            adCallback.onAdClose()
                        }

                        override fun onInterstitialShow() {
                            adCallback.onInterstitialShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_open")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_loaded")
                            adCallback.onAdLoaded(data)
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_inter_show_failed")
                        }


                    })
            }

            else -> {
                adCallback.onAdFailedToShow(AdError(1999, "Ad Not support", ""))
            }
        }

    }

    override fun requestRewardAd(
        context: Context,
        adId: String,
        adPlacement: String,
        adCallback: RewardAdCallBack
    ) {
        if (isCancelRequestAndShowAllAds) {
            adCallback.onAdFailedToLoad(LoadAdError(99, "ApRewardAd cancel Request And Show All Ads", "", null, null))
            return
        }
        FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load")
        when (adId.idToNetworkProvider()) {
            NetworkProvider.ADMOB -> {
                AdmobRewardAdFactory.getInstance()
                    .requestRewardAd(context, adId, object : RewardAdCallBack {
                        override fun onAdClose() {
                            adCallback.onAdClose()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_closed")
                        }

                        override fun onUserEarnedReward(rewardItem: RewardItem?) {
                            adCallback.onUserEarnedReward(rewardItem)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_user_earned")
                        }

                        override fun onRewardShow() {
                            adCallback.onRewardShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            adCallback.onAdLoaded(data)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load")
                            if (data is ContentAd.AdmobAd.ApRewardAd) {
                                data.rewardAd.setOnPaidEventListener { adValue ->
                                    val loadedAdapterResponseInfo: AdapterResponseInfo? =
                                        data.rewardAd.responseInfo.loadedAdapterResponseInfo

                                    FacebookTrackingManager.getInstance().logPurchase(adValue.valueMicros / 1000000.0, adValue.currencyCode)
                                    AppsFlyerTrackingManager.getInstance().logRevenue(
                                        adValue.valueMicros / 1000000.0,
                                        adId,
                                        AppsFlyerTrackingManager.AdType.REWARDED,
                                        adValue.currencyCode,
                                        adPlacement
                                    )
                                    FirebaseTrackingManager.getInstance().logEvent("ad_reward_paid", bundleOf().apply {
                                        putString("ad_platform", "ADMOB")
                                        putString("ad_placement", adPlacement)
                                        putString("ad_source", loadedAdapterResponseInfo?.adapterClassName)
                                        putString("ad_unit_name", adId)
                                    })
                                }
                            }
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show_failed")
                        }
                    })
            }

            NetworkProvider.MAX -> {
                MaxRewardAdFactory.getInstance()
                    .requestRewardAd(context, adId, object : RewardAdCallBack {
                        override fun onAdClose() {
                            adCallback.onAdClose()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_closed")
                        }

                        override fun onUserEarnedReward(rewardItem: RewardItem?) {
                            adCallback.onUserEarnedReward(rewardItem)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_user_earned")
                        }

                        override fun onRewardShow() {
                            adCallback.onRewardShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            adCallback.onAdLoaded(data)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show_failed")
                        }
                    })

            }
        }
    }

    override fun showRewardAd(
        activity: Activity,
        rewardedAd: ContentAd,
        adCallback: RewardAdCallBack
    ) {
        if (isCancelRequestAndShowAllAds) {
            adCallback.onAdFailedToShow(AdError(99, "ApRewardAd cancel Request And Show All Ads", "", null))
            return
        }
        when (rewardedAd) {
            is ContentAd.AdmobAd.ApRewardAd -> {
                AdmobRewardAdFactory.getInstance()
                    .showRewardAd(activity, rewardedAd.rewardAd, object : RewardAdCallBack {
                        override fun onAdClose() {
                            adCallback.onAdClose()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_closed")
                        }

                        override fun onUserEarnedReward(rewardItem: RewardItem?) {
                            adCallback.onUserEarnedReward(rewardItem)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_user_earned")
                        }

                        override fun onRewardShow() {
                            adCallback.onRewardShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            adCallback.onAdLoaded(data)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load")
                            if (data is ContentAd.AdmobAd.ApRewardAd) {
                                data.rewardAd.setOnPaidEventListener { adValue ->
                                    FacebookTrackingManager.getInstance().logPurchase(adValue.valueMicros / 1000000.0, adValue.currencyCode)
                                }
                            }
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show_failed")
                        }
                    })

            }

            is ContentAd.MaxContentAd.ApRewardAd -> {
                MaxRewardAdFactory.getInstance()
                    .showRewardAd(activity, rewardedAd.rewardAd, object : RewardAdCallBack {
                        override fun onAdClose() {
                            adCallback.onAdClose()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_closed")
                        }

                        override fun onUserEarnedReward(rewardItem: RewardItem?) {
                            adCallback.onUserEarnedReward(rewardItem)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_user_earned")
                        }

                        override fun onRewardShow() {
                            adCallback.onRewardShow()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show")
                        }

                        override fun onAdLoaded(data: ContentAd) {
                            adCallback.onAdLoaded(data)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load")
                        }

                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            adCallback.onAdFailedToLoad(loadAdError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_load_failed")
                        }

                        override fun onAdClicked() {
                            adCallback.onAdClicked()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_clicked")
                        }

                        override fun onAdImpression() {
                            adCallback.onAdImpression()
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_impression")
                        }

                        override fun onAdFailedToShow(adError: AdError) {
                            adCallback.onAdFailedToShow(adError)
                            FirebaseTrackingManager.getInstance().logEvent("ad_mrec_show_failed")
                        }
                    })
            }

            else -> {
                adCallback.onAdFailedToShow(AdError(1999, "Ad Not support", ""))
            }
        }
    }

    override fun isShowAdsIntervalValid(): Boolean {
        return System.currentTimeMillis() - previousAdCloseTime > adConfig.intervalBetweenInterstitial
    }

    override fun initMediation(context: Context) {
        //Applovin
        AppLovinPrivacySettings.setDoNotSell(true, context)
        VunglePrivacySettings.setGDPRStatus(true, "v1.0.0")
        VunglePrivacySettings.setCCPAStatus(true)
        //Mintegral
        val sdk = MBridgeSDKFactory.getMBridgeSDK()
        sdk.setConsentStatus(context, MBridgeConstans.IS_SWITCH_ON)
        val mBridgeSDK = MBridgeSDKFactory.getMBridgeSDK()
        mBridgeSDK.setDoNotTrackStatus(false)
        //Unity
        val gdprMetaData = MetaData(context)
        gdprMetaData["gdpr.consent"] = true
        gdprMetaData.commit()
        val ccpaMetaData = MetaData(context)
        ccpaMetaData["privacy.consent"] = true
        ccpaMetaData.commit()
        //IronSource
        IronSource.setConsent(true)
        IronSource.setMetaData("do_not_sell", "true")
    }

    companion object {
        private val TAG = AdmobFactoryImpl::class.simpleName
    }
}

@IntDef(BannerInlineStyle.SMALL_STYLE, BannerInlineStyle.LARGE_STYLE)
annotation class BannerInlineStyle {
    companion object {
        const val SMALL_STYLE = 0
        const val LARGE_STYLE = 1
    }
}