package com.afica.wallpaper.component.main.ui.settings

import android.content.Context
import android.provider.Settings.Global.getString
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.afica.wallpaper.R
import com.afica.wallpaper.base.viewmodel.BaseViewModel
import com.afica.wallpaper.utils.Constant
import com.afica.wallpaper.utils.FirebaseConfigManager
import com.afica.wallpaper.utils.SpManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject


@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val spManager: SpManager,
    val firebaseConfigManager :FirebaseConfigManager
) : BaseViewModel() {


    private val _settingsItems = MutableLiveData<List<SettingsItem>>()
    val settingsItems: LiveData<List<SettingsItem>> get() = _settingsItems

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val items = mutableListOf(
            SettingsItem(1, R.string.setting_language, R.drawable.settings_icon_language),
            SettingsItem(3, R.string.setting_shareapp, R.drawable.settings_icon_share),
            SettingsItem(5, R.string.setting_terms, R.drawable.settings_icon_term)
        )

        if (showRatting()) {
            items.add(SettingsItem(2, R.string.setting_ratingus, R.drawable.settings_icon_ratingus))
        }

        if (isShowPolicySetting()) {
            items.add(SettingsItem(4, R.string.setting_privacy, R.drawable.settings_icon_privacy))
        }

        _settingsItems.value = items.sortedBy { it.id }
    }



    private fun isShowPolicySetting(): Boolean {
        return spManager.getBoolean(
            Constant.KEY_SP_IS_SHOW_UMP_SETTING, false
        )
    }

    private fun showRatting(): Boolean{
        return !firebaseConfigManager.isReview
    }
}