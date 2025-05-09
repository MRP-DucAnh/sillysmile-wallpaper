package com.afica.wallpaper.component.language

import android.content.Intent
import android.graphics.Typeface
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ads.admob.helper.adnative.params.AdNativeState


import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.MainActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.component.main.ui.onboard.OnboardActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivityLanguageBinding
import com.afica.wallpaper.domain.layer.LanguageModel
import com.afica.wallpaper.utils.LocaleHelper
import com.afica.wallpaper.utils.SpManager
import com.afica.wallpaper.utils.ads.NativeAdsUtils
import com.afica.wallpaper.utils.setAppLanguage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LanguageActivity : BaseActivity<ActivityLanguageBinding>() {
    private var selectLanguageModel: LanguageModel? = null
    private val viewModel: LanguageViewModel by viewModels()
    private val languageAdapter = LanguageAdapter()

    @Inject
    lateinit var spManager: SpManager

    override fun provideViewBinding(): ActivityLanguageBinding {
        return ActivityLanguageBinding.inflate(layoutInflater)
    }

    override fun initViews() {
        loadOnBoardingNativeAd()
        viewBinding.rclLanguage.adapter = languageAdapter
        viewBinding.rclLanguage.layoutManager = LinearLayoutManager(this)
        viewBinding.rclLanguage.adapter = languageAdapter
        languageAdapter.onClick = {
            languageAdapter.selectLanguage(it.languageCode)
            languageAdapter.selectedLanguage()?.let { languageModel ->
                selectLanguageModel = languageModel
            }
            if (!AppMemmory.isGoFromSetting){
                initNativeAd2()
                AppMemmory.isGoFromSetting = true
            }
        }

        viewBinding.toolBar.btnLeft.setOnClickListener {
            finish()
        }
        viewBinding.toolBar.btnRight.visibility = View.VISIBLE
        viewBinding.toolBar.tvTitle.text = resources.getString(R.string.language)
        viewBinding.toolBar.tvTitle.setTextColor(resources.getColor(R.color.text_color, theme))
        if(!spManager.hasChosenLanguage()){
            viewBinding.toolBar.btnLeft.isVisible =false
        }
        viewBinding.toolBar.btnRight.setOnClickListener {
            if (languageAdapter.dataSet.find { it.selected } != null) {
                selectLanguageModel?.let { language ->
                    spManager.saveLanguage(language)
                    LocaleHelper.setLocale(
                        this@LanguageActivity,
                        language = selectLanguageModel?.languageCode ?: "en"
                    )
                }

                if (!spManager.hasChosenLanguage()) {
                    startActivity(Intent(this, OnboardActivity::class.java))
                } else {
                    HomeActivity.startNewTask(this@LanguageActivity)
                }
            }else{
                showToast(resources.getString(R.string.select_language_error))
            }
        }

    }

    override fun initObserver() {
        viewModel.listLanguageLive.observe(this) { languages ->
            languageAdapter.setData(ArrayList(languages))

            if (spManager.hasChosenLanguage()) {
                // Nếu đã chọn ngôn ngữ trước đó, giữ nguyên logic cũ
                val currentLanguage = spManager.getLanguage()
                languageAdapter.selectLanguage(currentLanguage.languageCode)
                selectLanguageModel = currentLanguage
            } else {
                // Nếu lần đầu tiên vào app, không chọn ngôn ngữ nào
                selectLanguageModel = null
            }

            if (viewModel.listLanguage == null) {
                viewModel.listLanguage = languages
            }
        }


        initNativeAd1()
    }

    override fun initData() {
        viewModel.loadListLanguage()

    }

    private fun initNativeAd1() {
        lifecycleScope.launch(Dispatchers.Main) {
            NativeAdsUtils.nativeLanguageA?.let { adHelper ->
                viewBinding.frAdsNative.let { adHelper.setNativeContentView(it) }
                viewBinding.shimmerContainerNative.let { adHelper.setShimmerLayoutView(it.shimmerContainerNative) }
                adHelper.nativeAd?.let { AdNativeState.Loaded(it) }?.let { adHelper.handleShowAds(it) }
            }
//                ?:run{
//                    reloadNativeLanguage1AndShow()
//                }
        }
    }

    private fun initNativeAd2() {
        Log.d("AdDebug", "initNativeAd2()")
        lifecycleScope.launch(Dispatchers.Main) {
            NativeAdsUtils.nativeLanguage2?.let { adHelper ->
                viewBinding.frAdsNative.let { adHelper.setNativeContentView(it) }
                viewBinding.shimmerContainerNative.let { adHelper.setShimmerLayoutView(it.shimmerContainerNative) }
                adHelper.nativeAd?.let { AdNativeState.Loaded(it) }?.let { adHelper.handleShowAds(it) }
            }
//                ?:run{
//                    reloadNativeLanguage2AndShow()
//                }
        }

    }

    private fun loadOnBoardingNativeAd() {
        val  shouldLoadAds = spManager.hasChosenLanguage()
        Log.d("AdDebug", "loadOnBoardingNativeAd: $shouldLoadAds")
        if (!shouldLoadAds){
            NativeAdsUtils.loadNativeOb1(this)
            NativeAdsUtils.loadNativeOb2(this)
            NativeAdsUtils.loadNativeFullScreen(this)
        }
    }

    fun reloadNativeLanguage1AndShow(){
        NativeAdsUtils.loadNativeLanguage1(this)
        lifecycleScope.launch {
            NativeAdsUtils.nativeLanguageA?.getAdNativeState()?.collect { state ->
                when (state) {
                    is AdNativeState.Loaded -> {
                        NativeAdsUtils.nativeLanguageA?.let { adHelper ->
                            viewBinding.frAdsNative.let { adHelper.setNativeContentView(it) }
                            viewBinding.shimmerContainerNative.let {
                                adHelper.setShimmerLayoutView(it.shimmerContainerNative)
                            }
                            adHelper.handleShowAds(state)
                        }
                        cancel() // dừng collect
                    }

                    is AdNativeState.Fail -> {
                        Log.d("AdDebug", "Load lại quảng cáo thất bại")
                        viewBinding.frAdsNative.visibility = View.GONE
                        cancel()
                    }

                    else -> {}
                }
            }

        }
    }

    fun reloadNativeLanguage2AndShow(){
        NativeAdsUtils.loadNativeLanguage1(this)
        lifecycleScope.launch {
            NativeAdsUtils.nativeLanguage2?.getAdNativeState()?.collect { state ->
                when (state) {
                    is AdNativeState.Loaded -> {
                        NativeAdsUtils.nativeLanguage2?.let { adHelper ->
                            viewBinding.frAdsNative.let { adHelper.setNativeContentView(it) }
                            viewBinding.shimmerContainerNative.let {
                                adHelper.setShimmerLayoutView(it.shimmerContainerNative)
                            }
                            adHelper.handleShowAds(state)
                        }
                        cancel() // dừng collect
                    }

                    is AdNativeState.Fail -> {
                        Log.d("AdDebug", "Load lại quảng cáo thất bại")
                        viewBinding.frAdsNative.visibility = View.GONE
                        cancel()
                    }

                    else -> {}
                }
            }

        }
    }
}