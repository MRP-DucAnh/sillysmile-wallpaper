package com.ads.admob.event

import android.app.Application
import android.content.Context
import android.util.Log
import com.appsflyer.AFAdRevenueData
import com.appsflyer.AdRevenueScheme
import com.appsflyer.AppsFlyerLib
import com.appsflyer.MediationNetwork
import com.appsflyer.adrevenue.AppsFlyerAdRevenue
import com.google.firebase.messaging.FirebaseMessaging
import java.util.Locale


class AppsFlyerTrackingManager private constructor(application: Application) {
    private var appsflyer: AppsFlyerLib? = null

    companion object {
        @Volatile
        private var INSTANCE: AppsFlyerTrackingManager? = null

        fun initialize(application: Application): AppsFlyerTrackingManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppsFlyerTrackingManager(application).also { INSTANCE = it }
            }
        }

        fun getInstance(): AppsFlyerTrackingManager {
            return INSTANCE
                ?: throw IllegalStateException("AppsFlyerTrackingManager is not initialized. Call initialize() first.")
        }
    }

    init {
        appsflyer = AppsFlyerLib.getInstance()
        appsflyer?.init("GajSCZB4Mzi5ruVZVHBMhG", null, application)
        appsflyer?.start(application)
        initAdRevenue(application)
        sendUninstallEvent(application)
    }

    private fun initAdRevenue(application: Application) {
        val afRevenueBuilder = AppsFlyerAdRevenue.Builder(application)
        AppsFlyerAdRevenue.initialize(afRevenueBuilder.build())
    }

    private fun sendUninstallEvent(context: Context) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("AppsFlyer", "Fetching FCM token failed", task.exception)
                return@addOnCompleteListener
            }
            val token = task.result
            AppsFlyerLib.getInstance().updateServerUninstallToken(context, token)
        }
    }

    fun logRevenue(revenue: Double, adUnit: String, adType: String, currency: String, placement: String) {
        val adRevenueData = AFAdRevenueData(
            "admob",
            MediationNetwork.GOOGLE_ADMOB,
            currency,
            revenue
        )

        val additionalParameters: MutableMap<String, Any> = HashMap()
        additionalParameters[AdRevenueScheme.COUNTRY] = Locale.getDefault().country
        additionalParameters[AdRevenueScheme.AD_UNIT] = adUnit
        additionalParameters[AdRevenueScheme.AD_TYPE] = adType
        additionalParameters[AdRevenueScheme.PLACEMENT] = placement
        appsflyer?.logAdRevenue(adRevenueData, additionalParameters)
    }

    object AdType {
        const val BANNER = "banner"
        const val NATIVE = "native"
        const val INTERSTITIAL = "interstitial"
        const val REWARDED = "rewarded"
        const val OPEN_RESUME = "open_resume"
    }
}