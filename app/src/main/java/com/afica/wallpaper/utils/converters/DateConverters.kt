package com.afica.wallpaper.utils.converters

import androidx.room.TypeConverter
import java.util.Date

object DateConverters {
    @TypeConverter
    @JvmStatic
    fun fromDate(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    @JvmStatic
    fun toDate(timestamp: Long?): Date? {
        return timestamp?.let { Date(it) }
    }
}