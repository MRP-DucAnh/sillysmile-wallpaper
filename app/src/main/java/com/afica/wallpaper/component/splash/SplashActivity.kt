package com.afica.wallpaper.component.splash

import android.animation.ValueAnimator
import android.content.DialogInterface
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.animation.addListener
import androidx.core.view.isVisible
import com.ads.admob.data.ContentAd
import com.ads.admob.helper.interstitial.InterstitialAdSplashConfig
import com.ads.admob.helper.interstitial.InterstitialAdSplashHelper
import com.ads.admob.helper.interstitial.params.InterstitialAdParam
import com.ads.admob.listener.InterstitialAdCallback

import com.afica.wallpaper.App
import com.afica.wallpaper.BuildConfig

import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.language.LanguageActivity
import com.afica.wallpaper.component.main.MainActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.onboard.OnboardActivity
import com.afica.wallpaper.databinding.ActivitySplashBinding
import com.afica.wallpaper.di.AppOpenAd
import com.afica.wallpaper.di.SplashAd2fInter
import com.afica.wallpaper.di.SplashAdInter
import com.afica.wallpaper.utils.Constant
import com.afica.wallpaper.utils.FirebaseConfigManager
import com.afica.wallpaper.utils.Logger
import com.afica.wallpaper.utils.SpManager
import com.afica.wallpaper.utils.Utils
import com.afica.wallpaper.utils.ads.AdPlacement
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.ads.NativeAdsUtils
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.LoadAdError

import dagger.hilt.android.AndroidEntryPoint
import java.util.Timer
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import kotlin.concurrent.schedule

@AndroidEntryPoint
class SplashActivity : BaseActivity<ActivitySplashBinding>() {

    @Inject
    lateinit var spManager: SpManager

    private val interAdSplashHelper by lazy { initInterAdSplash() }

    private fun loadSplashInter() {
        interAdSplashHelper.requestAds(InterstitialAdParam.Request)
    }
private fun initInterAdSplash(): InterstitialAdSplashHelper {
    val config = InterstitialAdSplashConfig(
        idAds = BuildConfig.inter_splash,
        idAdsPriority = BuildConfig.inter_splash_2f, // Nếu không có thì bỏ dòng này đi
        canShowAds = FirebaseConfigManager.instance().adConfig.enableInterSplash,
        canReloadAds = false,
        timeDelay = 5000L,
        timeOut = 30000L,
        showReady = true,
        adPlacement = AdPlacement.INTER_SPLASH
    )

    return InterstitialAdSplashHelper(
        activity = this,
        lifecycleOwner = this,
        config = config
    ).apply {
        registerAdListener(interAdCallBack)
    }
}

    private val interAdCallBack = object : InterstitialAdCallback {
        override fun onNextAction() {
            goToMainScreen()
        }

        override fun onAdClose() {
            goToMainScreen()
        }

        override fun onInterstitialShow() {
        }

        override fun onAdLoaded(data: ContentAd) {
        }

        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
            goToMainScreen()
        }

        override fun onAdClicked() {
        }

        override fun onAdImpression() {
        }

        override fun onAdFailedToShow(adError: AdError) {
            goToMainScreen()
        }
    }
    override fun provideViewBinding(): ActivitySplashBinding =
        ActivitySplashBinding.inflate(layoutInflater)




    override fun initViews() {
//        FirebaseConfigManager.instance().fetch(onFetchComplete = {
            checkConnection()
        // Thêm delay 1.5 giây cho Splash nhìn cho mượt
        Handler(Looper.getMainLooper()).postDelayed({
            goToMainScreen()
        }, 2500)
//        })
    }



    private fun checkConnection() {
        if (Utils.isConnected(this)) {
            BannerAdsUtils.initBannerSplash(this, this, viewBinding.frAdsBanner)
            loadSplashInter()
            loadLanguageNativeAd()
        } else {
            Utils.showAlertDialog(this,
                resources.getString(R.string.network_error), resources.getString(R.string.network_error_message),
                resources.getString(R.string.try_again), resources.getString(R.string.exit),
                false,
                { dialog, _ ->
                    dialog.dismiss()
                    checkConnection()
                }) { dialog: DialogInterface, _: Int ->
                dialog.dismiss()
                finish()
            }
        }
    }



    private fun goToMainScreen() {
        when {
            !spManager.hasChosenLanguage() -> {
                startActivity(Intent(this, LanguageActivity::class.java))
            }

            else -> {
                startActivity(Intent(this, HomeActivity::class.java))
            }
        }
        finish()
    }



    private fun loadLanguageNativeAd() {
        val shouldLoadAds = spManager.hasChosenLanguage()
        Log.d("AdDebug", "loadLanguageNativeAd: $shouldLoadAds")

        if (!shouldLoadAds) {
            NativeAdsUtils.loadNativeLanguage1(this)
            NativeAdsUtils.loadNativeLanguage2(this)
        }
    }




}
