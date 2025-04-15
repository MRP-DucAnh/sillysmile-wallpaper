package com.afica.wallpaper.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources.getSystem
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import androidx.core.content.ContextCompat
import com.afica.wallpaper.domain.layer.LanguageModel
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone


fun isTiramisuPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

fun Context?.isPermissionGranted(permission: String?): Boolean {
    val context = this
    return if (context == null || permission.isNullOrEmpty()) false else ContextCompat.checkSelfPermission(
        context,
        permission
    ) == PackageManager.PERMISSION_GRANTED
}

fun LanguageModel.toJson(): String {
    return Gson().toJson(this)
}

fun String.toLanguageModel(): LanguageModel? {
    return kotlin.runCatching {
        Gson().fromJson(this, LanguageModel::class.java)
    }.getOrNull()
}

fun Context.setAppLanguage(languageCode: String) {
    val locale = Locale(languageCode)
    Locale.setDefault(locale)
    val config = resources.configuration
    config.setLocale(locale)
    resources.updateConfiguration(config, resources.displayMetrics)
}

fun Context.getDeviceLanguage(): String {
    return Locale.getDefault().language
}

val Int.dp: Int get() = (this * getSystem().displayMetrics.density).toInt()

fun Long.convertTimeToDate(): String {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.timeInMillis = this
    val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return format.format(utc.time)
}

fun Long.format(format: String): String {
    val simpleDateFormat = SimpleDateFormat(format, Locale.getDefault())
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = this
    return simpleDateFormat.format(calendar.time)
}

inline fun <reified T : Parcelable> Intent.parcelable(key: String): T? = when {
    Build.VERSION.SDK_INT >= 33 -> getParcelableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableExtra(key) as? T
}

inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? = when {
    Build.VERSION.SDK_INT >= 33 -> getParcelable(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelable(key) as? T
}

inline fun <reified T : Parcelable> Intent.getParcelableArrayList(key: String): ArrayList<T>? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this.getParcelableArrayListExtra(key, T::class.java)
    } else {
        @Suppress("DEPRECATION") this.getParcelableArrayListExtra(key)
    }
}
