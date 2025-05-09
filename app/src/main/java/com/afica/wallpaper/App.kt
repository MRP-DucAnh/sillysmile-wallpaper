package com.afica.wallpaper

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import com.ads.admob.admob.AdmobFactory
import com.ads.admob.config.AdConfig
import com.ads.admob.config.NetworkProvider
import com.ads.admob.data.ContentAd
import com.ads.admob.helper.appoppen.AppResumeAdConfig
import com.ads.admob.helper.appoppen.AppResumeAdHelper
import com.ads.admob.listener.AppOpenAdCallBack

import com.afica.wallpaper.component.splash.SplashActivity
import com.afica.wallpaper.di.AppOpenAd
import com.afica.wallpaper.utils.FirebaseConfigManager
import com.afica.wallpaper.utils.LocaleHelper
import com.afica.wallpaper.utils.Logger
import com.afica.wallpaper.utils.SpManager
import com.afica.wallpaper.utils.ads.AdPlacement
import com.afica.wallpaper.utils.getDeviceLanguage
import com.google.android.gms.ads.AdActivity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.LoadAdError
import com.google.firebase.FirebaseApp
//import com.nth.adslib.AppOpenAdManager
import dagger.hilt.android.HiltAndroidApp
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@HiltAndroidApp
@Singleton
class App :   Application() {
    companion object {
    @SuppressLint("StaticFieldLeak")
    var context: Context? = null
    private var INSTACE: App? = null
    val instance get() = INSTACE
    var appResumeAdHelper: AppResumeAdHelper? = null
        private set

}

@Inject
lateinit var spManager: SpManager

private fun initAppOpenAd(): AppResumeAdHelper {
    val listClassInValid = mutableListOf<Class<*>>()
    listClassInValid.add(AdActivity::class.java)
    listClassInValid.add(SplashActivity::class.java)
    val config = AppResumeAdConfig(
        idAds = BuildConfig.appopen_resume,
        listClassInValid = listClassInValid,
        canShowAds = true,
        networkProvider = NetworkProvider.ADMOB,
        adPlacement = AdPlacement.APP_OPEN_RESUME
    )
    return AppResumeAdHelper(
        application = this,
        lifecycleOwner = ProcessLifecycleOwner.get(),
        config = config
    )
}



override fun onCreate() {
    super.onCreate()
    INSTACE = this
    context = applicationContext
//    NetworkUtil.initNetwork(this)

    FirebaseApp.initializeApp(this)
    FirebaseConfigManager.instance().fetch()
    val adConfig = AdConfig.Builder()
        .intervalBetweenInterstitial(1000)
        .buildVariantProduce(false)
        .mediationProvider(NetworkProvider.ADMOB)
        .listTestDevices(arrayListOf("A892A859E8E7913E68EE8EEC700EAC9D"))
        .build()
    AdmobFactory.INSTANCE.initAdmob(this, adConfig)

    appResumeAdHelper = initAppOpenAd()
    appResumeAdHelper?.registerAdListener(object : AppOpenAdCallBack {
        override fun onAppOpenAdShow() {
            Logger.e("onAppOpenAdShow: ")
        }

        override fun onAppOpenAdClose() {
            Logger.e("onAppOpenAdClose: ")
        }

        override fun onAdLoaded(data: ContentAd) {
            Logger.e("onAdLoaded: ")
        }

        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
            Logger.e("onAdFailedToLoad: ")
        }

        override fun onAdClicked() {
            Logger.e("onAdClicked: ")
        }

        override fun onAdImpression() {
            Logger.e("onAdImpression: ")
        }

        override fun onAdFailedToShow(adError: AdError) {
            Logger.e("onAdFailedToShow: ")
        }

    })

}


override fun onConfigurationChanged(newConfig: Configuration) {
    val locale = getDeviceLanguage()
    val language = spManager.getLanguage()
    LocaleHelper.onAttach(this, language.languageCode)
    super.onConfigurationChanged(newConfig)
}

override fun attachBaseContext(base: Context?) {
    val context = LocaleHelper.onAttach(base, Locale.getDefault().language)
    super.attachBaseContext(context)
}
}
