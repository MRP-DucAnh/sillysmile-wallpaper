package com.afica.wallpaper.utils.shareimg

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object ImageUtils {

    // Download Bitmap từ URL
    suspend fun downloadBitmap(context: Context, urlString: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            return@withContext  if (urlString.startsWith("file:///android_asset/")) {
                // Đọc file từ thư mục assets
                val assetPath = urlString.removePrefix("file:///android_asset/")
                val assetManager = context.assets
                assetManager.open(assetPath).use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)
                }
            } else if (urlString.startsWith("file://") || urlString.startsWith("/storage/")) {
                // Đọc file từ hệ thống file nội bộ
                val filePath = if (urlString.startsWith("file://")) {
                    urlString.removePrefix("file://")
                } else {
                    urlString
                }
                BitmapFactory.decodeFile(filePath)
            } else {
                // Tải ảnh từ URL (nếu không phải đường dẫn file)
                val url = URL(urlString)
                val connection = url.openConnection()
                if (connection is HttpURLConnection) {
                    connection.connect()
                    val inputStream = connection.inputStream
                    BitmapFactory.decodeStream(inputStream).also {
                        inputStream.close()
                        connection.disconnect()
                    }
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }




    // Lưu ảnh vào thư viện ảnh
    suspend fun saveToGallery(context: Context, bitmap: Bitmap) {
        withContext(Dispatchers.IO) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "wallpaper_${System.currentTimeMillis()}.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val contentResolver = context.contentResolver
            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

            if (uri != null) {
                val outputStream = contentResolver.openOutputStream(uri)
                if (outputStream != null) {
                    try {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                        outputStream.close()

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            contentValues.clear()
                            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                            contentResolver.update(uri, contentValues, null, null)
                        }

                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Wallpaper downloaded to gallery", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Failed to save image to gallery", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to open output stream", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to create image URI", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    // Lưu ảnh tạm vào cache
    suspend fun saveBitmapToCache(context: Context, bitmap: Bitmap): File? = withContext(Dispatchers.IO) {
        return@withContext try {
            val file = File(context.cacheDir, "shared_wallpaper.jpg")
            file.outputStream().use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    // Chia sẻ ảnh
    suspend fun shareImage(context: Context, bitmap: Bitmap) {
        val file = saveBitmapToCache(context, bitmap) ?: run {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show()
            }
            return
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        withContext(Dispatchers.Main) {
            context.startActivity(Intent.createChooser(shareIntent, "Share wallpaper via"))
        }
    }



    fun getUriFromPath(context: Context, path: String): Uri {
        val file = File(path)
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }


    // Chia sẻ nhiều ảnh
    suspend fun shareMultipleImages(context: Context, bitmaps: List<Bitmap>) {
        withContext(Dispatchers.IO) {
            try {
                val imageUris = bitmaps.mapIndexedNotNull { index, bitmap ->
                    try {
                        val file = File(context.cacheDir, "shared_wallpaper_$index.jpg")
                        FileOutputStream(file).use { outputStream ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                        }
                        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }

                if (imageUris.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to save images", Toast.LENGTH_SHORT).show()
                    }
                    return@withContext
                }

                val shareIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "image/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(imageUris))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                withContext(Dispatchers.Main) {
                    context.startActivity(Intent.createChooser(shareIntent, "Share wallpapers via"))
                }

            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error sharing images", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

}