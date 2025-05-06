package com.afica.wallpaper.component.main.ui.features

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import com.afica.wallpaper.databinding.ActivityInterestingBinding
import androidx.recyclerview.widget.LinearLayoutManager
import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.main.ui.home.HomeActivity
import com.afica.wallpaper.utils.SpManager
import com.afica.wallpaper.utils.handledoubleclick.setSafeOnClickListener
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class InterestingActivity : BaseActivity<ActivityInterestingBinding>() {
    @Inject
    lateinit var spManager: SpManager

    private val viewModel: InterestingViewModel by viewModels()
    private lateinit var interestingAdapter: InterestingAdapter


    override fun provideViewBinding(): ActivityInterestingBinding {
        return ActivityInterestingBinding.inflate(
            layoutInflater
        )
    }

    override fun initViews() {
        super.initViews()
//        NativeAdsUtils.loadAndShowNativeFeature(this, this, viewBinding.frAdsNative,viewBinding.shimmerContainerNative.shimmerContainerNative)
//        viewBinding.shimmerContainerNative.cta.visibility = View.GONE
//        viewBinding.nextBtn.visibility = View.GONE
        interestingAdapter = InterestingAdapter(this)

        viewBinding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@InterestingActivity)
            adapter = interestingAdapter
        }
        //xử lý nhấn vào từng nút
        interestingAdapter.onClick = {
                item ->
            // Khi bật switch thì show CTA của native ad
//            viewBinding.shimmerContainerNative.cta.visibility = View.VISIBLE
//            viewBinding.nextBtn.visibility = View.VISIBLE
        }

        viewBinding.nextBtn.setSafeOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            spManager.setChosenLanguage()
        }
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.items.observe(this) { items ->
            interestingAdapter.setData(ArrayList(items))
        }
    }

}