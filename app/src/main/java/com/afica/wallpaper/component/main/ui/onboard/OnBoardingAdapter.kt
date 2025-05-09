package com.afica.wallpaper.component.main.ui.onboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.ads.admob.helper.adnative.NativeAdHelper
import com.ads.admob.helper.adnative.params.AdNativeState
import com.afica.wallpaper.base.adapter.BaseAdapter
import com.afica.wallpaper.component.main.adapter.BaseAdapterPosition

import com.afica.wallpaper.databinding.ItemOnboardingBinding
import kotlin.compareTo


class OnBoardingAdapter : BaseAdapterPosition<OnBoarding, ItemOnboardingBinding>() {

    private var nativeAdHelper: NativeAdHelper? = null

    fun setNativeAdHelper(helper: NativeAdHelper?) {
        this.nativeAdHelper = helper
    }

    override fun provideViewBinding(parent: ViewGroup): ItemOnboardingBinding {
        return ItemOnboardingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    }

    override fun binData(viewBinding: ItemOnboardingBinding, item: OnBoarding, position: Int) {
        viewBinding.apply {
            if (dataSet.size > 3 && position == 2) {
                frAdsNative.isVisible = true
                nativeAdHelper?.let { helper ->
                    viewBinding.frAdsNative?.let { helper.setNativeContentView(it) }
                    viewBinding.shimmerContainerNative?.let { helper.setShimmerLayoutView(it.shimmerContainerNative) }

                    helper.nativeAd?.let { AdNativeState.Loaded(it) }?.let { helper.handleShowAds(it) }
                }
            } else {
                frAdsNative.isVisible = false
                topImg.setImageResource(item.backgroundId)
            }
        }
    }



}