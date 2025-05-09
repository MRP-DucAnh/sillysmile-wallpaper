package com.ads.admob.helper.reward.test

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.ads.admob.AdmobManager
import com.ads.admob.admob.AdmobFactory
import com.ads.admob.cmp.ConsentManager
import com.ads.admob.data.ContentAd
import com.ads.admob.dialog.LoadingAdsDialog
import com.ads.admob.helper.reward.RewardAdConfig
import com.ads.admob.helper.reward.params.AdRewardState
import com.ads.admob.listener.RewardAdCallBack
import com.ads.admob.listener.RewardAdRequestCallBack
import com.ads.admob.listener.RewardAdShowCallBack
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class RewardAdHelper private constructor(private val context: Context, private val adPlacement: String) {
    private var isCancelRequestAndShowAllAds = false

    private var rewardAdConfig: RewardAdConfig =
        RewardAdConfig(idAds = "", canShowAds = true, canReloadAds = true, adPlacement = "reward")

    fun setRewardAdConfig(config: RewardAdConfig) {
        rewardAdConfig = config
    }

    private var adRewardState = if (canRequestAds()) AdRewardState.None else AdRewardState.Fail
    var rewardAdValue: ContentAd? = null
        private set

    private var loadingAdsDialog: LoadingAdsDialog? = null
    private var requestShowCount = 0
    private var loadingJob: Job? = null
    private fun cancelLoadingJob() {
        loadingJob?.cancel()
        loadingJob = null
    }

    fun cancelRequestAndShowAllAds(isPurchased: Boolean) {
        adRewardState.emit(AdRewardState.None)
        rewardAdValue = null
        isCancelRequestAndShowAllAds = isPurchased
    }


    private fun canRequestAds(): Boolean {
        val isConsented = if (context is Activity) {
            ConsentManager.getInstance(context).getConsentResult(context)
        } else {
            true
        }
        return rewardAdConfig.canShowAds && !isCancelRequestAndShowAllAds && isConsented
    }

    fun AdRewardState.emit(state: AdRewardState) = apply {
        adRewardState = state
    }

    fun requestInterAds(
        context: Context,
        rewardAdRequestCallBack: RewardAdRequestCallBack
    ) {
        if (canRequestAds()) {
            if (requestValid()) {
                Log.e(TAG, "requestInterAds: $adPlacement")
                adRewardState.emit(AdRewardState.Loading)
                AdmobFactory.INSTANCE
                    .requestRewardAd(
                        context,
                        rewardAdConfig.idAds,
                        rewardAdConfig.adPlacement,
                        object : RewardAdCallBack {
                            override fun onAdClose() {
                            }

                            override fun onUserEarnedReward(rewardItem: RewardItem?) {
                            }

                            override fun onRewardShow() {
                                adRewardState.emit(AdRewardState.Showed)
                            }

                            override fun onAdLoaded(data: ContentAd) {
                                rewardAdValue = data
                                adRewardState.emit(AdRewardState.Loaded)
                                rewardAdRequestCallBack.onAdLoaded(data)
                            }

                            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                adRewardState.emit(AdRewardState.Fail)
                                rewardAdRequestCallBack.onAdFailedToLoad(loadAdError)
                            }

                            override fun onAdClicked() {
                            }

                            override fun onAdImpression() {
                                adRewardState.emit(AdRewardState.Showed)
                            }

                            override fun onAdFailedToShow(adError: AdError) {
                            }

                        }
                    )
            } else {
                Log.e(TAG, "requestInterAds $adPlacement: Invalid")
                rewardAdRequestCallBack.onAdFailedToLoad(
                    LoadAdError(
                        99,
                        "request Invalid",
                        "",
                        null,
                        null
                    )
                )
            }
        } else {
            Log.e(TAG, "requestInterAds $adPlacement: canRequestAds = false")
            adRewardState.emit(AdRewardState.Fail)
            rewardAdRequestCallBack.onAdFailedToLoad(
                LoadAdError(
                    99,
                    "can request = false",
                    "",
                    null,
                    null
                )
            )
        }
    }

    fun forceShowRewardAd(
        context: Activity,
        lifecycleOwner: LifecycleOwner,
        rewardAdShowCallBack: RewardAdShowCallBack
    ) {
        if (isCancelRequestAndShowAllAds) {
            Log.e(TAG, "$adPlacement forceShowRewardAd:Cancel Request And Show All Ads ")
            rewardAdShowCallBack.onAdClose()
            return
        }
        if (rewardAdConfig.showByTime != 1) {
            requestShowCount++
        }
        if (rewardAdValue != null && adRewardState == AdRewardState.Loaded) {
            try {
                lifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
                    AdmobManager.adsShowFullScreen()
                    showDialogLoading(context)
                    delay(800)
                    AdmobFactory.INSTANCE
                        .showRewardAd(
                            context,
                            rewardAdValue!!,
                            object : RewardAdCallBack {

                                override fun onAdClose() {
                                    AdmobManager.adsFullScreenDismiss()
                                    rewardAdShowCallBack.onAdClose()
                                    cancelLoadingJob()
                                    dismissDialog()
                                }

                                override fun onUserEarnedReward(rewardItem: RewardItem?) {
                                }

                                override fun onRewardShow() {
                                    cancelLoadingJob()
                                    dismissDialog()
                                    rewardAdShowCallBack.onRewardShow()
                                    adRewardState.emit(AdRewardState.Showed)
                                }


                                override fun onAdLoaded(data: ContentAd) {
                                }

                                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                }

                                override fun onAdClicked() {

                                }

                                override fun onAdImpression() {
                                    cancelLoadingJob()
                                    dismissDialog()
                                    adRewardState.emit(AdRewardState.Showed)
                                }

                                override fun onAdFailedToShow(adError: AdError) {
                                    cancelLoadingJob()
                                    dismissDialog()
                                    AdmobManager.adsFullScreenDismiss()
                                    rewardAdShowCallBack.onAdFailedToShow(adError)
                                    adRewardState.emit(AdRewardState.ShowFail)

                                }

                            })

                    loadingJob = lifecycleOwner.lifecycleScope.launch {
                        delay(1000)
                        dismissDialog()
                    }

                }
            } catch (ex: Exception) {
                cancelLoadingJob()
                dismissDialog()
                AdmobManager.adsFullScreenDismiss()
                rewardAdShowCallBack.onAdFailedToShow(
                    AdError(
                        1999,
                        "reward show Exception : ${ex.message}",
                        ""
                    )
                )
            }
        } else if (adRewardState != AdRewardState.Loading) {
            AdmobManager.adsFullScreenDismiss()
            rewardAdShowCallBack.onAdClose()
        } else {
            rewardAdShowCallBack.onAdFailedToShow(AdError(1999, "ads requesting", ""))
        }
    }


    private fun dismissDialog() {
        try {
            Log.e(TAG, "dismissDialog: wqe")
            val activity = loadingAdsDialog?.ownerActivity
            if (activity != null && !activity.isDestroyed && activity.windowManager != null) {
                Log.e(TAG, "dismissDialog: ffkkk")
                loadingAdsDialog?.dismiss()
                loadingAdsDialog = null
            }
        } catch (e: Exception) {
            Log.e(TAG, "dismissDialog: ${e.message}")
        }
    }

    private fun showDialogLoading(context: Activity) {
        if (loadingAdsDialog == null) {
            loadingAdsDialog = LoadingAdsDialog(context)
        }
        if (loadingAdsDialog?.isShowing == true) {
            loadingAdsDialog?.dismiss()
        }
        loadingAdsDialog?.setOwnerActivity(context)
        loadingAdsDialog?.show()
    }

    private fun requestValid(): Boolean {
        val showConfigValid = (rewardAdConfig.showByTime == 1
                || requestShowCount % rewardAdConfig.showByTime ==
                if (rewardAdConfig.showByTime <= 2) {
                    1
                } else {
                    rewardAdConfig.showByTime - 1
                })
        val valueValid =
            (rewardAdValue == null
                    && (adRewardState != AdRewardState.Loading && adRewardState != AdRewardState.Loaded)
                    )
                    || adRewardState == AdRewardState.Showed
        return canRequestAds() && showConfigValid && valueValid
    }

    companion object {
        private val TAG = RewardAdHelper::class.simpleName

        // Map to hold singleton instances with their associated IDs
        private val instances = mutableMapOf<String, RewardAdHelper>()

        // Method to get or create singleton instances
        @Synchronized
        fun getInstance(context: Context, adPlacement: String): RewardAdHelper {
            return instances.getOrPut(adPlacement) { RewardAdHelper(context, adPlacement) }
        }
    }
}