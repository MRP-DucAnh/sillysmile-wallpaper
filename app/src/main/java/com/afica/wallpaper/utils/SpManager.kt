package com.afica.wallpaper.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.afica.wallpaper.App
import com.afica.wallpaper.R
import com.afica.wallpaper.domain.layer.LanguageModel

class SpManager(private val preferences: SharedPreferences) {
    companion object {
        private var instance: SpManager? = null

        fun getInstance(context: Context): SpManager {
            if (instance == null) {
                instance = SpManager(PreferenceManager.getDefaultSharedPreferences(context))
            }
            return instance!!
        }

        fun getInstance(): SpManager {
            if (instance == null) {
                instance = App.context?.let {
                    PreferenceManager.getDefaultSharedPreferences(
                        it
                    )
                }?.let { SpManager(it) }
            }
            return instance!!
        }
    }

    fun saveLanguage(languageModel: LanguageModel) {
        preferences.edit().putString(Constant.KEY_SP_CURRENT_LANGUAGE, languageModel.toJson())
            .apply()
    }

    fun getLanguage(): LanguageModel {
        return preferences.getString(Constant.KEY_SP_CURRENT_LANGUAGE, "")?.toLanguageModel()
            ?: LanguageModel("en", R.drawable.ic_english, R.string.english)
    }

    fun getShowOnBoarding(): Boolean {
        return preferences.getBoolean(Constant.KEY_SP_SHOW_ONBOARDING, true)
    }

    fun saveOnBoarding() {
        preferences.edit().putBoolean(Constant.KEY_SP_SHOW_ONBOARDING, false).apply()
    }

    //xử lý chọn ngôn ngữ:
    fun hasChosenLanguage(): Boolean {
        return preferences.getBoolean(Constant.KEY_SP_HAS_CHOSEN_LANGUAGE, false)
    }

    fun setChosenLanguage() {
        preferences.edit().putBoolean(Constant.KEY_SP_HAS_CHOSEN_LANGUAGE, true).apply()
    }

    fun putBoolean(key: String, value: Boolean) {
        val editor = preferences.edit()
        editor.putBoolean(key, value)
        editor.apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean): Boolean = preferences.getBoolean(key, defaultValue)



}