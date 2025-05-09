package com.afica.wallpaper.utils.ads

import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LifecycleOwner
import com.ads.admob.BannerCollapsibleGravity
import com.ads.admob.helper.banner.BannerAdConfig
import com.ads.admob.helper.banner.BannerAdHelper
import com.ads.admob.helper.banner.params.BannerAdParam
import com.afica.wallpaper.BuildConfig
import com.afica.wallpaper.utils.FirebaseConfigManager


object BannerAdsUtils {
    fun initBannerSplash(activity: AppCompatActivity, lifecycleOwner: LifecycleOwner, bannerContentView: FrameLayout) {
        val config = BannerAdConfig(
            idAds = BuildConfig.banner_splash,
            canShowAds = FirebaseConfigManager.instance().adConfig.enableBannerSplash,
            canReloadAds = false,
            adPlacement = "banner_splash"
        )
//            .apply {
//            collapsibleGravity = BannerCollapsibleGravity.BOTTOM //Nếu là banner collap thì thêm đoạn apply này, không thì bỏ đi.
//        }

        val bannerAdHelper = BannerAdHelper(activity = activity, lifecycleOwner = lifecycleOwner, config = config)
        bannerAdHelper.setBannerContentView(bannerContentView)
        bannerAdHelper.requestAds(BannerAdParam.Request)
    }

    fun initBannerAll(activity: AppCompatActivity, lifecycleOwner: LifecycleOwner, bannerContentView: FrameLayout) {
        val config = BannerAdConfig(
            idAds = BuildConfig.banner_all,
            canShowAds = FirebaseConfigManager.instance().adConfig.enableBannerAllScreen,
            canReloadAds = false,
            adPlacement = "banner_all"
        )
//            .apply {
//            collapsibleGravity = BannerCollapsibleGravity.BOTTOM //Nếu là banner collap thì thêm đoạn apply này, không thì bỏ đi.
//        }

        val bannerAdHelper = BannerAdHelper(activity = activity, lifecycleOwner = lifecycleOwner, config = config)
        bannerAdHelper.setBannerContentView(bannerContentView)
        bannerAdHelper.requestAds(BannerAdParam.Request)
    }
}


//    fun initBannerCollap(activity: AppCompatActivity, lifecycleOwner: LifecycleOwner, bannerContentView: FrameLayout) {
//        val config = BannerAdConfig(
//            idAds = BuildConfig.banner_collap,
//            canShowAds = FirebaseConfigManager.instance().adConfig.enableBannerCollap,
//            canReloadAds = false,
//            adPlacement = "banner_collap"
//        ) .apply {
//            collapsibleGravity = BannerCollapsibleGravity.BOTTOM //Nếu là banner collap thì thêm đoạn apply này, không thì bỏ đi.
//        }
//
//        val bannerAdHelper = BannerAdHelper(activity = activity, lifecycleOwner = lifecycleOwner, config = config)
//        bannerAdHelper.setBannerContentView(bannerContentView)
//        bannerAdHelper.requestAds(BannerAdParam.Request)
//    }

