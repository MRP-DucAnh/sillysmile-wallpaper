package com.afica.wallpaper.domain.layer

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class AdConfig(
    @SerializedName("inter_splash") @Expose var enableInterSplash: Boolean = true,
    @SerializedName("native_language") @Expose var enableNativeLanguage: Boolean = true,
    @SerializedName("native_language_s2") @Expose var enableNativeLanguageS2: Boolean = true,
    @SerializedName("native_onboarding") @Expose var enableNativeOnBoarding: Boolean = true,
    @SerializedName("native_feature") @Expose var enableNativeFeature: Boolean = true,

    @SerializedName("app_open") @Expose var enableAppOpen: Boolean = true,
    @SerializedName("inter_home") @Expose var enableInterHome: Boolean = true,
    @SerializedName("banner_splash") @Expose var enableBannerSplash: Boolean = true,
    @SerializedName("banner_all_screen") @Expose var enableBannerAllScreen: Boolean = true,
    @SerializedName("native_full_screen") @Expose var enableNativeFullscreen: Boolean = true
)