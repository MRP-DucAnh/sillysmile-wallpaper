package com.ads.admob.event

import android.app.Application
import com.facebook.FacebookSdk
import com.facebook.appevents.AppEventsLogger
import java.math.BigDecimal
import java.util.Currency


class FacebookTrackingManager private constructor(application: Application) {
    private var logger: AppEventsLogger? = null

    companion object {
        @Volatile
        private var INSTANCE: FacebookTrackingManager? = null

        fun initialize(application: Application): FacebookTrackingManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FacebookTrackingManager(application).also { INSTANCE = it }
            }
        }

        fun getInstance(): FacebookTrackingManager {
            return INSTANCE
                ?: throw IllegalStateException("FirebaseTrackingManager is not initialized. Call initialize() first.")
        }
    }

    init {
        FacebookSdk.sdkInitialize(application);
        FacebookSdk.fullyInitialize()
        AppEventsLogger.activateApp(application);
        logger = AppEventsLogger.newLogger(application)

    }

    fun logPurchase(amount: Double, currency: String?) {
        if (amount > 0.0) {
            logger?.logPurchase(BigDecimal.valueOf(amount), Currency.getInstance(currency))
        }
    }
}