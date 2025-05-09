package com.ads.admob.event

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics

class FirebaseTrackingManager private constructor(context: Context) {
    private var firebaseAnalytics: FirebaseAnalytics? = null

    companion object {
        @Volatile
        private var INSTANCE: FirebaseTrackingManager? = null

        fun initialize(context: Context): FirebaseTrackingManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FirebaseTrackingManager(context).also { INSTANCE = it }
            }
        }

        fun getInstance(): FirebaseTrackingManager {
            return INSTANCE
                ?: throw IllegalStateException("FirebaseTrackingManager is not initialized. Call initialize() first.")
        }
    }

    init {
        firebaseAnalytics = FirebaseAnalytics.getInstance(context)
    }

    fun logEvent(eventName: String, data: Bundle? = null) {
        firebaseAnalytics?.logEvent(eventName, data)
    }
}