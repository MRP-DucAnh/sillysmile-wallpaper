package com.ads.admob.listener

import com.ads.admob.data.ContentAd


interface AppOpenAdCallBack : LiffUpAdCallback<ContentAd> {
    fun onAppOpenAdShow()
    fun onAppOpenAdClose()
}