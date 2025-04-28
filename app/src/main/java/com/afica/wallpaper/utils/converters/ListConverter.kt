package com.afica.wallpaper.utils.converters

import androidx.room.TypeConverter
import com.google.gson.Gson

class ListConverter {
    private val gson = Gson()
    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.split(",")?.map { it.trim() }
    }


}