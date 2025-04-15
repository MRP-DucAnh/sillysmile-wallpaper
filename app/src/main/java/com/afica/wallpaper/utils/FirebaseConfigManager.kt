package com.afica.wallpaper.utils

import com.afica.wallpaper.domain.layer.AdConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.gson.Gson


class FirebaseConfigManager {

    companion object {
        const val KEY_ADS_STATUS_ENABLE = "ad_config"
        const val KEY_IS_REVIEW = "is_review"

        private var mInstance: FirebaseConfigManager = FirebaseConfigManager()
        fun instance(): FirebaseConfigManager {
            return mInstance
        }
    }

    private val mMaxTryTime = 5
    private var mTryTime = 0

    var adConfig = AdConfig()
    var isReview = false

    fun fetch(onFetchComplete: (() -> Unit)? = null) {
        val longCache = 15 * 60L
        FirebaseRemoteConfig.getInstance().fetch(longCache).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Logger.e("load config success")
                FirebaseRemoteConfig.getInstance().activate()
                isReview = FirebaseRemoteConfig.getInstance().getBoolean(KEY_IS_REVIEW)
                Logger.e("FirebaseConfigManager : $isReview")
                val json = FirebaseRemoteConfig.getInstance().getString(KEY_ADS_STATUS_ENABLE)
                Logger.e("FirebaseConfigManager : $json")
                if (json.isEmpty()) {
                    tryFetchAgain(onFetchComplete)
                } else {
                    try {
                        adConfig = Gson().fromJson(json, AdConfig::class.java)
                        onFetchComplete?.invoke()
                    } catch (e: Exception) {
                        tryFetchAgain(onFetchComplete)
                        Logger.e(e.message)
                    }
                }

            } else {
                tryFetchAgain(onFetchComplete)
                Logger.e("load config fail")
            }
        }
    }

    private fun tryFetchAgain(onFetchComplete: (() -> Unit)? = null) {
        ++mTryTime
        if (mTryTime < mMaxTryTime) {
            fetch(onFetchComplete)
        } else {
            mTryTime = 0
            onFetchComplete?.invoke()
        }
    }
}