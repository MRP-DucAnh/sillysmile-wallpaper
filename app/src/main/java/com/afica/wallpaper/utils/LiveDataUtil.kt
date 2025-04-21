package com.afica.wallpaper.utils

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData

inline fun <T> LiveData<T>.observeAndApply(owner: LifecycleOwner, crossinline observer: (T) -> Unit)
{ observe(owner, { it?.let(observer) }) }