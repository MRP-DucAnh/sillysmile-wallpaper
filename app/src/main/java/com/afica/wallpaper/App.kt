package com.afica.wallpaper


import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.res.Configuration

import androidx.lifecycle.ProcessLifecycleOwner
import com.ads.admob.admob.AdmobFactory
import com.ads.admob.cmp.ConsentManager
import com.ads.admob.cmp.interfaces.OnConsentResponse
import com.ads.admob.config.AdConfig
import com.ads.admob.config.NetworkProvider
import com.ads.admob.data.ContentAd
import com.ads.admob.helper.appoppen.AppResumeAdConfig
import com.ads.admob.helper.appoppen.AppResumeAdHelper
import com.ads.admob.listener.AppOpenAdCallBack
import com.afica.wallpaper.component.main.ui.animationsetting.AnimationSettingActivity

import com.afica.wallpaper.component.splash.SplashActivity
import com.afica.wallpaper.di.AppOpenAd
import com.afica.wallpaper.utils.Constant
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
class App : Application() {
    @Inject
    lateinit var spManager: SpManager

    companion object {
        var context: Context? = null
        private var mInstance: App? = null
        val instance get() = mInstance
        var appResumeAdHelper: AppResumeAdHelper? = null
            private set
    }

    private fun initAppOpenAd(): AppResumeAdHelper {
        val listClassInValid = mutableListOf<Class<*>>()
        listClassInValid.add(AdActivity::class.java)
        listClassInValid.add(SplashActivity::class.java)
        listClassInValid.add(AnimationSettingActivity::class.java)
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
        mInstance = this
        context = applicationContext
        FirebaseApp.initializeApp(this)
        FirebaseConfigManager.instance().fetch()
    }

    fun initConsentManager(activity: Activity, action: () -> Unit) {
        val consentManager = ConsentManager.getInstance(activity)
        consentManager.initReleaseConsent(onConsentResponse = object : OnConsentResponse {
            override fun onResponse(errorMessage: String?) {
                Logger.e("onResponse: $errorMessage")
                if (consentManager.canRequestAds) {
//                    initBilling()
                    initAdmob()
                }
                action.invoke()
            }

            override fun onPolicyRequired(isRequired: Boolean) {
                Logger.e("onPolicyRequired: $isRequired")
                spManager.putBoolean(Constant.KEY_SP_IS_SHOW_UMP_SETTING, isRequired)
            }
        })
    }

    private fun initAdmob() {
        Logger.e("initAdmob")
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

//    private fun initBilling() {
//        val listPurchaseItem: MutableList<IapItem> = ArrayList()
//        listPurchaseItem.add(IapItem(Constant.IAP_PREMIUM_UPGRADE, IapType.PURCHASE))
//        listPurchaseItem.add(IapItem(Constant.IAP_WEEKLY, IapType.SUBSCRIPTION))
//        IapFactory.initialize(this, listPurchaseItem, false)
//        IapFactory.getInstance()
//            .registerBillingClientConnectionListener(object : BillingClientConnectionListener {
//                override fun onConnected(status: Boolean, billingResponseCode: Int) {
//                    Logger.e("onConnected: $status $billingResponseCode")
//                }
//            })
//
//        IapFactory.getInstance().registerPurchaseServiceListener(object : PurchaseServiceListener {
//            override fun onPricesUpdated(iapKeyPrices: Map<String, List<DataWrappers.ProductDetails>>) {
//                Logger.e("onPricesUpdated: ${IapFactory.getInstance().isProductPurchased()}")
//            }
//
//            override fun onProductPurchased(purchaseInfo: DataWrappers.PurchaseInfo?) {
//                Logger.e("onProductPurchased: ")
//                initPurchased(IapFactory.getInstance().isProductPurchased())
//                if (IapFactory.getInstance().isProductPurchased() && purchaseInfo?.sku == Constant.IAP_PREMIUM_UPGRADE) {
//                    spManager.setPremiumUpgraded(true)
//                }
//            }
//
//            override fun onProductRestored(purchaseInfo: DataWrappers.PurchaseInfo?) {
//                Logger.e("onProductRestored: ")
//                initPurchased(IapFactory.getInstance().isProductPurchased())
//            }
//
//            override fun onPurchaseFailed(
//                purchaseInfo: DataWrappers.PurchaseInfo?,
//                billingResponseCode: Int?
//            ) {
//                Logger.e("onPurchaseFailed: $billingResponseCode")
//            }
//        })
//    }
//
//    private fun initPurchased(isPurchased: Boolean) {
//        CoroutineScope(Dispatchers.Main).launch {
//            if (isPurchased) {
//                AdmobFactory.INSTANCE.cancelRequestAndShowAllAds()
//            }
//            NativeAdsUtils.cancelAllAds(isPurchased)
//            context?.let { RewardAdsUtils.cancelAllAds(it, isPurchased) }
//            context?.let { InterAdsUtils.cancelAllAds(it, isPurchased) }
//            BannerAdsUtils.cancelAllAds(isPurchased)
//            appResumeAdHelper?.cancelRequestAndShowAllAds(isPurchased)
//            spManager.setPurchased(isPurchased)
//            Logger.e("initPurchased: $isPurchased")
//        }
//    }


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