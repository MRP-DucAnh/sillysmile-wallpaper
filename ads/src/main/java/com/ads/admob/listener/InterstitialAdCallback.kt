package com.ads.admob.listener

import com.ads.admob.data.ContentAd


interface InterstitialAdCallback : LiffUpAdCallback<ContentAd> {
    fun onNextAction()
    fun onAdClose()
    fun onInterstitialShow()
}