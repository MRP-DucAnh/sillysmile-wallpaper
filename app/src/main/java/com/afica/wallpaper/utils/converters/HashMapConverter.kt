package com.afica.wallpaper.utils.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * TypeConverter để chuyển đổi giữa HashMap<String, String> và chuỗi JSON khi lưu vào cơ sở dữ liệu Room.
 */
object HashMapConverter {

    /**
     * Chuyển đổi từ đối tượng HashMap<String, String> sang chuỗi JSON.
     *
     * @param value Đối tượng HashMap<String, String> cần chuyển đổi.
     * @return Chuỗi JSON hoặc null nếu value là null.
     */
    @TypeConverter
    @JvmStatic
    fun fromHashMap(value: HashMap<String, String>?): String? {
        return Gson().toJson(value)
    }

    /**
     * Chuyển đổi từ chuỗi JSON sang đối tượng HashMap<String, String>.
     *
     * @param value Chuỗi JSON cần chuyển đổi.
     * @return Đối tượng HashMap<String, String> hoặc null nếu value là null.
     */
    @TypeConverter
    @JvmStatic
    fun toHashMap(value: String?): HashMap<String, String>? {
        val type = object : TypeToken<HashMap<String, String>>() {}.type
        return Gson().fromJson(value, type)
    }
}