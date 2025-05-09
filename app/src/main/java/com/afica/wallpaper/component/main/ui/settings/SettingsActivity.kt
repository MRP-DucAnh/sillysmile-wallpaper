package com.afica.wallpaper.component.main.ui.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.SyncStateContract
import android.view.Gravity
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager

import com.afica.wallpaper.BuildConfig

import com.afica.wallpaper.R
import com.afica.wallpaper.base.activity.BaseActivity
import com.afica.wallpaper.component.language.LanguageActivity
import com.afica.wallpaper.data.AppMemmory
import com.afica.wallpaper.databinding.ActivitySettingsBinding
import com.afica.wallpaper.utils.Constant
import com.afica.wallpaper.utils.Logger
import com.afica.wallpaper.utils.ads.BannerAdsUtils
import com.afica.wallpaper.utils.ads.NativeAdsUtils
import com.afica.wallpaper.utils.dialog.DialogManager
import com.google.android.ump.UserMessagingPlatform

import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingsActivity : BaseActivity<ActivitySettingsBinding>(){

    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var settingsAdapter: SettingsAdapter


    override fun provideViewBinding(): ActivitySettingsBinding {
        return ActivitySettingsBinding.inflate(layoutInflater)
    }


    override fun initViews() {
        super.initViews()
        setUpToolBarView()
        BannerAdsUtils.initBannerAll(this, this, viewBinding.frAdsBanner)

        settingsAdapter = SettingsAdapter(this)

        viewBinding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@SettingsActivity)
            adapter = settingsAdapter
        }

        //xử lý nhấn vào từng nút
        settingsAdapter.onClick = {
            it ->
            when (it.id){
               1 ->{
                    loadLanguageNativeAd()
                   AppMemmory.isGoFromSetting = true
                    startActivity(Intent(this@SettingsActivity, LanguageActivity::class.java))
               }
                2->{
                    DialogManager.showRatingDialog(this@SettingsActivity) { rating ->
                        if (rating >= 4) {
                            openPlayStore()

                            // Ẩn dialog sau 2 giây
                            Handler(Looper.getMainLooper()).postDelayed({
                                DialogManager.dismissRatingDialog()
                            }, 2000)
                        }
                    }
                }
                3->{
                    openShareApp()
                }
                4->{
                    showPolicySetting()
                }
                5->{
                    openUrl(Constant.URL_PRIVACY_POLICY)
                }
            }

        }

    }

    private fun showPolicySetting() {
        //Show form khi click Policy Setting Button
//        ConsentManager.getInstance(activity).launchPrivacyForm {  }


    }

    private fun openPlayStore() {
        val packageName = packageName // Lấy package hiện tại
        try {
            // Mở trực tiếp trong Google Play App
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
            intent.setPackage("com.android.vending")
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            // Nếu không có Google Play, mở trong trình duyệt
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
            startActivity(intent)
        }
    }

    private fun openShareApp(){
        val intent = Intent(Intent.ACTION_SEND)
        intent.setType("text/plain")
        intent.putExtra(Intent.EXTRA_SUBJECT, resources.getString(R.string.app_name))
        intent.putExtra(Intent.EXTRA_TEXT, "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}")
        startActivity(Intent.createChooser(intent, resources.getString(R.string.choose_one)))
    }

    private fun openUrl(url: String?) {
        if (url.isNullOrBlank()) {
            return
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
        }

    }

    private fun setUpToolBarView(){
        viewBinding.apply {
            toolBar.tvTitle.text = getString(R.string.setting_language)
            //change text color ?
            toolBar.btnRight.visibility = View.GONE
            toolBar.tvTitle.setTextColor(resources.getColor(R.color.text_color, theme))
            toolBar.btnRightImg.setImageTintList(ColorStateList.valueOf(resources.getColor(R.color.white, theme)))

        }

        //set Onclick
        viewBinding.apply {
            toolBar.btnLeft.setOnClickListener{
                onBackPressedDispatcher.onBackPressed()
            }
            toolBar.btnRight.setOnClickListener {
//                startActivity(Intent(this@SettingsActivity, SettingsActivity::class.java))
            }
        }
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.settingsItems.observe(this) { items ->
            settingsAdapter.setData(ArrayList(items))
        }
    }

    private fun initBannerAd() {

    }

    override fun onResume() {
        super.onResume()
        initBannerAd()
    }

    fun loadLanguageNativeAd() {
        NativeAdsUtils.loadNativeLanguage1(this)
//        NativeAdsUtils.loadNativeLanguage2(this)

    }


}