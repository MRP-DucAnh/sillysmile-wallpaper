package com.afica.wallpaper.component.main.ui.onboard

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.ads.admob.helper.adnative.params.AdNativeState

import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.features.InterestingActivity

import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.databinding.ActivityOnboardBinding
import com.afica.wallpaper.utils.SpManager
import com.afica.wallpaper.utils.ads.NativeAdsUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.text.compareTo

@AndroidEntryPoint
class OnboardActivity : BaseActivity<ActivityOnboardBinding>() {

    private val viewModel: OnboardViewModel by viewModels()
    private val onBoardingAdapter = OnBoardingAdapter()


    override fun provideViewBinding(): ActivityOnboardBinding {
        return ActivityOnboardBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Không làm gì cả để chặn nút back
            }
        })
    }
    override fun initData() {
        viewModel.getListOnBoarding()
    }

    override fun initViews() {
        super.initViews()
//        val adapter = OnboardPagerAdapter(this)
        viewBinding.viewPager.adapter = onBoardingAdapter

        // Kết nối ViewPager2 với DotsIndicator
        viewBinding.dotsIndicator.attachTo(viewBinding.viewPager)

        viewBinding.nextBtn.setOnClickListener {
            val nextPosition = viewModel.currentOnboard + 1
            if (nextPosition < onBoardingAdapter.itemCount) {
                viewModel.setCurrent(nextPosition)
                viewBinding.viewPager.currentItem = nextPosition
            } else {
                goToInterestingFeatures()
            }
        }

        viewBinding.nextImg.setOnClickListener {
            // Ví dụ: đi đến MainActivity hoặc tính năng thú vị
            val nextPosition = viewModel.currentOnboard + 1
            if (nextPosition < onBoardingAdapter.itemCount) {
                viewModel.setCurrent(nextPosition)
                viewBinding.viewPager.currentItem = nextPosition
            } else {

            }
        }


        // Kết nối ViewPager2 với DotsIndicator
        viewBinding.dotsIndicator.attachTo(viewBinding.viewPager)

        // Lắng nghe sự thay đổi của ViewPager2
        setViewPagerListener()

        loadFeatureNativeAd()
    }


    override fun initObserver() {
        super.initObserver()
        viewModel.listOnBoardingLiveData.observe(this) {
            onBoardingAdapter.setData(ArrayList(it))
            initNativeFullScreen()
        }

        viewModel.currentOnboardScreenLive.observe(this) { position ->

            when (position) {
                0 -> {
                    setupViewOb(
                        getString(R.string.onboard_title_1),
                        getString(R.string.onboard_desc_1),
                        getString(R.string.onboard_btn_next)
                    )
                    initMultiNativeAd(0)
                    hideViewsForFullScreenAds(false)
                    viewBinding.frAdsNative.isVisible = true
                    viewBinding.adsNextBtn.isVisible = false
                }

                1 -> {
                    setupViewOb(
                        getString(R.string.onboard_title_2),
                        getString(R.string.onboard_desc_2),
                        getString(R.string.onboard_btn_next)
                    )
                    initMultiNativeAd(1)
                    hideViewsForFullScreenAds(false)
                    viewBinding.frAdsNative.isVisible = true
                    viewBinding.adsNextBtn.isVisible = false
                }

                2 -> {
                    viewBinding.nextImg.isVisible = false
                    hideViewsForFullScreenAds(true)
                   viewBinding.frAdsNative.isVisible = false
                    viewBinding.adsNextBtn.isVisible = true
                    lifecycleScope.launch {
                        kotlinx.coroutines.delay(2000)
                        viewBinding.nextImg.isVisible = true
                    }
                }

                3 -> {
                    setupViewOb(
                        getString(R.string.onboard_title_3),
                        getString(R.string.onboard_desc_3),
                        getString(R.string.onboard_btn_next)
                    )
                    hideViewsForFullScreenAds(false)
                    viewBinding.frAdsNative.isVisible = false
                    viewBinding.adsNextBtn.isVisible = false
                }
            }
        }
    }

    private fun hideViewsForFullScreenAds(hide: Boolean) {
        viewBinding.activityViewFrame.isVisible = !hide
    }


    private fun setupViewOb(tv1: String, tv2: String, textBtn: String) {
        viewBinding.tv1.text = tv1
        viewBinding.tv2.text = tv2
        viewBinding.nextBtn.text = textBtn
    }

    private fun setViewPagerListener() {
        viewBinding.viewPager.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                viewModel.setCurrent(position)
            }
        })
    }

    //gắn quảng cáo cho onboard
    private fun initMultiNativeAd(position: Int) {
        when (position) {
            0 -> {
                initNativeOnboarding1()
            }
            1 -> {
                initNativeOnboarding2()
            }
        }
    }


    private fun initNativeOnboarding1() {
        lifecycleScope.launch(Dispatchers.Main) {
            NativeAdsUtils.nativeOb1?.let { adHelper ->
                viewBinding.frAdsNative.let { adHelper.setNativeContentView(it) }
                viewBinding.shimmerContainerNative.let { adHelper.setShimmerLayoutView(it.shimmerContainerNative) }
                adHelper.nativeAd?.let { AdNativeState.Loaded(it) }
                    ?.let { adHelper.handleShowAds(it) }
            }
        }

    }

    private fun initNativeOnboarding2() {
        lifecycleScope.launch(Dispatchers.Main) {
            NativeAdsUtils.nativeOb2?.let { adHelper ->
                viewBinding.frAdsNative.let { adHelper.setNativeContentView(it) }
                viewBinding.shimmerContainerNative.let { adHelper.setShimmerLayoutView(it.shimmerContainerNative) }
                adHelper.nativeAd?.let { AdNativeState.Loaded(it) }
                    ?.let { adHelper.handleShowAds(it) }
            }
        }
    }


    private fun initNativeFullScreen() {
        if (NativeAdsUtils.nativeFullScreen?.nativeAd != null) {
            NativeAdsUtils.nativeFullScreen?.let {
                onBoardingAdapter.setNativeAdHelper(it)
            }
        } else {
            // Xóa item có backgroundId = 2 khỏi cả ViewModel và Adapter
            val updatedList = viewModel.listOnBoardingLiveData.value?.toMutableList() ?: return
            val itemToRemove = updatedList.find { it.backgroundId == 2 }
            if (itemToRemove != null) {
                updatedList.remove(itemToRemove)

                // Cập nhật lại LiveData
                viewModel.listOnBoardingLiveData.value = updatedList

                // Nếu vị trí hiện tại lớn hơn hoặc bằng size mới -> reset về item cuối
                val newSize = updatedList.size
                if (viewModel.currentOnboard >= newSize) {
                    viewModel.setCurrent(newSize - 1)
                    viewBinding.viewPager.currentItem = newSize - 1
                }

                // Cập nhật lại adapter
                onBoardingAdapter.setData(ArrayList(updatedList))
            }
        }
    }



    private fun goToInterestingFeatures() {
        val intent = Intent(this, InterestingActivity::class.java)
        startActivity(intent)

    }

    private fun loadFeatureNativeAd() {
            NativeAdsUtils.loadNativeFeature(this)
    }


}