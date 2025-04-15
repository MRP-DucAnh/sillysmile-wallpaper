package com.afica.wallpaper.utils

import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.afica.wallpaper.data.database.AppMemmory
import java.io.IOException



// Lớp VideoPicker dùng để chọn video từ thư viện thiết bị
class VideoPicker(private val context: Context) {
    private var onVideoPickedCallback: ((String) -> Unit)? = null
    private var pickMedia: ActivityResultLauncher<PickVisualMediaRequest>? = null

    // Constructor dành cho ComponentActivity
    constructor(activity: ComponentActivity) : this(activity as Context) {
        pickMedia = activity.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            handleVideoPicked(uri)
        }
    }

    // Constructor dành cho Fragment
    constructor(fragment: Fragment) : this(fragment.requireContext()) {
        pickMedia = fragment.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            handleVideoPicked(uri)
        }
    }

    /**
     * Phương thức mở trình chọn video.
     * @param onVideoPicked Callback nhận đường dẫn video đã chọn.
     */
    fun pickVideo(onVideoPicked: (String) -> Unit) {
        onVideoPickedCallback = onVideoPicked
        pickMedia?.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }

    /**
     * Xử lý video sau khi được chọn.
     * @param uri Đường dẫn URI của video.
     */
    private fun handleVideoPicked(uri: Uri?) {
        if (uri != null) {
            val path = uri.toString()
//            AppMemmory.currentVideoPath = path // Lưu đường dẫn video vào bộ nhớ tạm
            saveVideoPath(path)  // Gọi hàm lưu video path vào file
            onVideoPickedCallback?.invoke(path)
        }
    }

    /**
     * Lưu đường dẫn video vào bộ nhớ trong của ứng dụng.
     * @param videoPath Đường dẫn video cần lưu.
     */
    private fun saveVideoPath(videoPath: String) {
        try {
            context.openFileOutput("URL", Context.MODE_PRIVATE).use {
                it.write(videoPath.toByteArray())
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}


