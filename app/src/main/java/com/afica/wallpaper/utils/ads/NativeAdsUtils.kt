//package com.afficaglobal.callscreen.utils.ads
//
//import android.widget.FrameLayout
//import androidx.appcompat.app.AppCompatActivity
//import androidx.fragment.app.FragmentActivity
//import androidx.lifecycle.DefaultLifecycleObserver
//import androidx.lifecycle.LifecycleOwner
//import androidx.lifecycle.ProcessLifecycleOwner
//import androidx.lifecycle.lifecycleScope
//import com.ads.admob.data.ContentAd
//import com.ads.admob.helper.AdOptionVisibility
//import com.ads.admob.helper.adnative.NativeAdConfig
//import com.ads.admob.helper.adnative.NativeAdHelper
//import com.ads.admob.helper.adnative.params.NativeAdParam
//import com.ads.admob.listener.NativeAdCallback
//import com.afficaglobal.callscreen.BuildConfig
//import com.afficaglobal.callscreen.utils.FirebaseConfigManager
//import com.afficaglobal.callscreen.utils.Logger
//import com.afficaglobal.callscreen.utils.SpManager
//import com.facebook.shimmer.ShimmerFrameLayout
//import com.google.android.gms.ads.AdError
//import com.google.android.gms.ads.LoadAdError
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//
//object NativeAdsUtils {
//
//    private val lifecycleOwner = ProcessLifecycleOwner.get()
//    lateinit var spManager: SpManager
//    fun initSpManager(sp: SpManager) {
//        spManager = sp
//    }
//
//    init {
//        lifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
//            override fun onDestroy(owner: LifecycleOwner) {
//                destroyAds()
//            }
//        })
//    }
//    private val nativeAdHelpers = mutableMapOf<String, NativeAdHelper>()
//    var nativeLanguageA: NativeAdHelper? = null
//    var nativeLanguage2: NativeAdHelper? = null
//
//    private fun destroyAds() {
//        nativeLanguageA = null
//        nativeLanguage2 = null
//        nativeAdHelpers.clear()
//    }
//
//    fun destroyAd(adKey: String) {
//        nativeAdHelpers[adKey]?.cancel() // hủy coroutine & ẩn view
//        nativeAdHelpers.remove(adKey)
//    }
//
//
//    fun loadNativeLanguage1(activity: AppCompatActivity) {// Nếu vào 1 lần bỏ isSecond đi
//        val idAds =  BuildConfig.native_lanugage_1_1
//        val placement =  "native_lanugage_1_1"
//        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeLanguage
//
//        val nativeAdConfig = NativeAdConfig(
//            idAds,
//            canShowAds = isEnable,
//            canReloadAds = false,
//            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
//            adPlacement = placement
//        )
//        nativeLanguageA = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply {
//            adVisibility = AdOptionVisibility.GONE
//        }
//        nativeLanguageA?.requestAds(NativeAdParam.Request)
//        Logger.e("loadNativeLanguageA")
//    }
//
//    fun loadNativeLanguage2(activity: AppCompatActivity) {// Nếu vào 1 lần bỏ isSecond đi
//        val idAds =  BuildConfig.native_language_1_2
//        val placement =  "native_language_1_2"
//        val isEnable = FirebaseConfigManager.instance().adConfig.enableNativeLanguage
//
//        val nativeAdConfig = NativeAdConfig(
//            idAds,
//            canShowAds = isEnable,
//            canReloadAds = false,
//            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
//            adPlacement = placement
//        )
//        nativeLanguage2 = NativeAdHelper(activity, lifecycleOwner, nativeAdConfig).apply {
//            adVisibility = AdOptionVisibility.GONE
//        }
//        nativeLanguage2?.requestAds(NativeAdParam.Request)
//        Logger.e("loadNativeLanguageA")
//    }
//
//    fun loadNativeAd(
//        activity: AppCompatActivity,
//        adKey: String, // Ví dụ: "native_language_1", "native_onboarding"
//        adUnitId: String,
//        placement: String,
//        layoutId: Int,
//        isReloadable: Boolean = false,
//        isEnabled: Boolean = true,
//        visibility: AdOptionVisibility = AdOptionVisibility.GONE
//    ) {
//        val config = NativeAdConfig(
//            idAds = adUnitId,
//            canShowAds = isEnabled,
//            canReloadAds = isReloadable,
//            layoutId = layoutId,
//            adPlacement = placement
//        )
//
//        val helper = NativeAdHelper(activity, lifecycleOwner, config).apply {
//            adVisibility = visibility
//            requestAds(NativeAdParam.Request)
//        }
//
//        nativeAdHelpers[adKey] = helper
//    }
//
//
//     fun loadOnBoardingNativeAd(activity: AppCompatActivity) {
//        val isSecond = spManager.hasChosenLanguage()
////        loadNativeAd(
////            activity = activity,
////            adKey = "native_full_screen",
////            adUnitId = if (isSecond) BuildConfig.native_full_screen_2 else BuildConfig.native_full_screen,
////            placement = "native_full_screen",
////            layoutId = com.ads.admob.R.layout.layout_native_fullscreen_view,
////            isReloadable = false,
////            isEnabled = FirebaseConfigManager.instance().adConfig.enableNativeFullscreen
////        )
////    onboarding1
//        loadNativeAd(
//            activity = activity,
//            adKey = "native_onboarding_1",
//            adUnitId =  BuildConfig.native_onboarding_1_1,
//            placement =  "native_onboarding_1_1",
//            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
//            isReloadable = false,
//            isEnabled = FirebaseConfigManager.instance().adConfig.enableNativeOnBoarding
//        )
//        //    onboarding2
//        loadNativeAd(
//            activity = activity,
//            adKey = "native_onboarding_2",
//             BuildConfig.native_onboarding_1_2,
//            placement = "native_onboarding_1_2",
//            layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
//            isReloadable = false,
//            isEnabled = FirebaseConfigManager.instance().adConfig.enableNativeOnBoarding
//        )
//    }
//
//    private fun createAdCallbackForFallback(
//        onLoaded: () -> Unit,
//        onFailed: () -> Unit
//    ): NativeAdCallback {
//        return object : NativeAdCallback {
//            override fun onAdLoaded(data: ContentAd) {
//                Logger.d("2f loaded ok ✅")
//                onLoaded()
//            }
//
//            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
//                Logger.d("2f failed ❌ ${loadAdError.message}")
//                onFailed()
//            }
//
//            override fun populateNativeAd() {}
//            override fun onAdClicked() {}
//            override fun onAdImpression() {}
//            override fun onAdFailedToShow(adError: AdError) {}
//        }
//    }
//
//    fun loadOnboardingFullScreen2fWithFallback(activity: AppCompatActivity) {
//        val isSecond = spManager.hasChosenLanguage()
//        val adKey2f = "native_full_screen"
//        val adKeyFallback = "native_full_screen"
//
//        val helper2f = getNativeHelper(adKey2f)
//
//        // Đăng ký callback để xử lý fallback
//        helper2f?.registerAdListener(
//            createAdCallbackForFallback(
//                onLoaded = {
//                    Logger.d("✅ Load native 2f thành công")
//                    // Bạn có thể show ngay nếu muốn
//                },
//                onFailed = {
//                    Logger.d("⛔ Load native 2f thất bại -> fallback")
//                    loadNativeAd(
//                        activity = activity,
//                        adKey = adKeyFallback,
//                        adUnitId =  BuildConfig.native_full_screen,
//                        placement =  "native_full_screen",
//                        layoutId = com.ads.admob.R.layout.layout_native_fullscreen_view,
//                        isEnabled = FirebaseConfigManager.instance().adConfig.enableNativeFullscreen
//                    )
//                }
//            )
//        )
//
//        // Gọi load như bình thường
//        loadNativeAd(
//            activity = activity,
//            adKey = adKey2f,
//            adUnitId =  BuildConfig.native_full_screen_2f,
//            placement =  "native_full_screen_2f",
//            layoutId = com.ads.admob.R.layout.layout_native_fullscreen_view,
//            isEnabled = FirebaseConfigManager.instance().adConfig.enableNativeFullscreen
//        )
//    }
//
////
//fun loadAndShowNativeFeature(
//    activity: FragmentActivity, lifecycleOwner: LifecycleOwner, nativeContentView: FrameLayout, shimmerContainerNative: ShimmerFrameLayout
//) {
//    val config = NativeAdConfig(
//        BuildConfig.native_feature,
//        canShowAds = FirebaseConfigManager.instance().adConfig.enableNativeLanguage,
//        canReloadAds = false,
//        layoutId = com.ads.admob.R.layout.layout_native_ad_view_type1,
//        adPlacement = "native_feature"
//    )
//
//    val nativeAdHelper = NativeAdHelper(
//        activity, lifecycleOwner, config
//    ).apply {
//        adVisibility = AdOptionVisibility.GONE
//    }
//
//    activity.lifecycleScope.launch(Dispatchers.IO) {
//        nativeAdHelper.setNativeContentView(nativeContentView)
//        nativeAdHelper.setShimmerLayoutView(shimmerContainerNative)
//        nativeAdHelper.requestAds(NativeAdParam.Request)
//    }
//}
//
//
//
//    fun getNativeHelper(adKey: String): NativeAdHelper? {
//        return nativeAdHelpers[adKey]
//    }
//}