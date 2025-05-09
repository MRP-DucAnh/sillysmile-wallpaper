package com.afica.wallpaper.utils.ads



import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.ads.admob.helper.AdOptionVisibility
import com.ads.admob.helper.adnative.NativeAdConfig
import com.ads.admob.helper.adnative.NativeAdHelper
import com.ads.admob.helper.adnative.params.NativeAdParam
import com.afica.wallpaper.BuildConfig
import com.afica.wallpaper.utils.FirebaseConfigManager
import com.afica.wallpaper.utils.Logger

import com.facebook.shimmer.ShimmerFrameLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object NativeAdsUtils {

    private val lifecycleOwner = ProcessLifecycleOwner.get()

    init {
        lifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                destroyAds()
            }
        })
    }
    private val nativeAdHelpers = mutableMapOf<String, NativeAdHelper>()
    var nativeLanguageA: NativeAdHelper? = null
    var nativeLanguage2: NativeAdHelper? = null
    var nativeFullScreen: NativeAdHelper? = null


    var nativeOb1: NativeAdHelper? = null
    var nativeOb2: NativeAdHelper? = null
    var nativeFeature: NativeAdHelper? = null
    private fun destroyAds() {
        nativeLanguageA = null
        nativeLanguage2 = null

        nativeOb2 = null
        nativeOb1 = null
        nativeAdHelpers.clear()
    }

    fun destroyAd(adKey: String) {
        nativeAdHelpers[adKey]?.cancel() // hủy coroutine & ẩn view
        nativeAdHelpers.remove(adKey)
    }

    fun loadNativeOb1(activity: AppCompatActivity) {// Nếu vào 1 lần bỏ isSecond đi
        val idAds =  BuildConfig.native_onboarding1_1
        val placement =  "native_onboarding_1_1"
        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeOnBoarding

        val nativeAdConfig = NativeAdConfig(
            idAds,
            canShowAds = isEnable,
            canReloadAds = false,
            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
            adPlacement = placement
        )
        nativeOb1 = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply {
            adVisibility = AdOptionVisibility.GONE
        }
        nativeOb1?.requestAds(NativeAdParam.Request)
        Logger.e("loadNativeLanguageA")
    }

    fun loadNativeOb2(activity: AppCompatActivity) {// Nếu vào 1 lần bỏ isSecond đi
        val idAds =  BuildConfig.native_onboarding1_2
        val placement =  "native_onboarding_1_2"
        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeOnBoarding

        val nativeAdConfig = NativeAdConfig(
            idAds,
            canShowAds = isEnable,
            canReloadAds = false,
            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
            adPlacement = placement
        )
        nativeOb2 = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply {
            adVisibility = AdOptionVisibility.GONE
        }
        nativeOb2?.requestAds(NativeAdParam.Request)
        Logger.e("loadNativeLanguageA")
    }


    fun loadNativeLanguage1(activity: AppCompatActivity) {// Nếu vào 1 lần bỏ isSecond đi
        val idAds =  BuildConfig.native_language_1_1
        val placement =  "native_lanugage_1_1"
        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeLanguage

        val nativeAdConfig = NativeAdConfig(
            idAds,
            canShowAds = isEnable,
            canReloadAds = false,
            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
            adPlacement = placement
        )
        nativeLanguageA = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply {
            adVisibility = AdOptionVisibility.GONE
        }
        nativeLanguageA?.requestAds(NativeAdParam.Request)
        Logger.e("loadNativeLanguageA")
    }

    fun loadNativeLanguage2(activity: AppCompatActivity) {// Nếu vào 1 lần bỏ isSecond đi
        val idAds =  BuildConfig.native_language_1_2
        val placement =  "native_language_1_2"
        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeLanguage

        val nativeAdConfig = NativeAdConfig(
            idAds,
            canShowAds = isEnable,
            canReloadAds = false,
            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
            adPlacement = placement
        )
        nativeLanguage2 = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply {
            adVisibility = AdOptionVisibility.GONE
        }
        nativeLanguage2?.requestAds(NativeAdParam.Request)
        Logger.e("loadNativeLanguage2")
    }

    fun loadNativeAd(
        activity: AppCompatActivity,
        adKey: String, // Ví dụ: "native_language_1", "native_onboarding"
        adUnitId: String,
        placement: String,
        layoutId: Int,
        isReloadable: Boolean = false,
        isEnabled: Boolean = true,
        visibility: AdOptionVisibility = AdOptionVisibility.GONE
    ) {
        val config = NativeAdConfig(
            idAds = adUnitId,
            canShowAds = isEnabled,
            canReloadAds = isReloadable,
            layoutId = layoutId,
            adPlacement = placement
        )

        val helper = NativeAdHelper(activity, lifecycleOwner, config).apply {
            adVisibility = visibility
            requestAds(NativeAdParam.Request)
        }

        nativeAdHelpers[adKey] = helper
    }

    fun loadNativeFeature(activity: AppCompatActivity) {// Nếu vào 1 lần bỏ isSecond đi
        val idAds =  BuildConfig.native_permission
        val placement =  "native_permission"
        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeOnBoarding

        val nativeAdConfig = NativeAdConfig(
            idAds,
            canShowAds = isEnable,
            canReloadAds = false,
            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
            adPlacement = placement
        )
        nativeFeature = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply {
            adVisibility = AdOptionVisibility.GONE
        }
        nativeFeature?.requestAds(NativeAdParam.Request)
        Logger.e("loadNativeFeature")
    }



    fun loadNativeFullScreen(
        activity: AppCompatActivity
    ) {
        val isAds = BuildConfig.native_full_screen
        val idAds1 = BuildConfig.native_full_screen_2f
        val placement = "native_full_screen"
        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeFullscreen


        val nativeAdConfig = NativeAdConfig(
            idAds = isAds,
            idAdsPriority = idAds1, // Uu tien
            canShowAds = isEnable,
            canReloadAds = false,
            layoutId = com.ads.admob.R.layout.layout_native_fullscreen_view,
            adPlacement = placement
        )
        nativeFullScreen = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply{
            adVisibility = AdOptionVisibility.GONE
        }
        nativeFullScreen?.requestAds(NativeAdParam.Request)
        Logger.e("loadNativeFullScreen")
    }



    //
    fun loadAndShowNativeFeature(
        activity: FragmentActivity, lifecycleOwner: LifecycleOwner, nativeContentView: FrameLayout, shimmerContainerNative: ShimmerFrameLayout
    ) {
        val config = NativeAdConfig(
            BuildConfig.native_permission,
            canShowAds = FirebaseConfigManager.instance().adConfig.enableNativeFeature,
            canReloadAds = false,
            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
            adPlacement = "native_feature"
        )

        val nativeAdHelper = NativeAdHelper(
            activity, lifecycleOwner, config
        ).apply {
            adVisibility = AdOptionVisibility.GONE
        }

        activity.lifecycleScope.launch(Dispatchers.IO) {
            nativeAdHelper.setNativeContentView(nativeContentView)
            nativeAdHelper.setShimmerLayoutView(shimmerContainerNative)
            nativeAdHelper.requestAds(NativeAdParam.Request)
        }
    }



    fun getNativeHelper(adKey: String): NativeAdHelper? {
        return nativeAdHelpers[adKey]
    }
}