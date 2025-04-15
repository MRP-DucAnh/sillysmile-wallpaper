package com.afica.wallpaper.utils



import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import com.afica.wallpaper.data.database.AppMemmory

import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileManager {
    companion object {
        var directory = ""
        private fun createFilePath(context: Context, extension: String = "jpg"): File {
            //create folder
            val folder = File(
                (context.getExternalFilesDir(null).toString()
//                        +"/" + context.packageName
                        ) + "/images"
            )
            directory = folder.absolutePath
            if (!folder.exists()) {
                folder.mkdirs()
            }
            //create file
            val timeStamp: String =
                SimpleDateFormat("dd_MM_yyyy_HHmmss", Locale.ENGLISH).format(Date())
            val mImageName = "MI_$timeStamp.$extension"
            return File(folder.path + File.separator + mImageName)
        }

        fun saveImageToExternalDir(uri: Uri, context: Context, extension: String = "jpg"): File? {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val contentFile = createFilePath(context, extension)
                    val outputStream: OutputStream = FileOutputStream(contentFile)
                    val buffer = ByteArray(500)
                    var bytesRead: Int

                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        outputStream.write(buffer, 0, bytesRead)
                    }

                    inputStream.close()
                    outputStream.close()

                    return contentFile
                }
            } catch (e: Exception) {
                //nothing
            }
            return null
        }

        fun storeImage(image: Bitmap, context: Context, quality: Int = 100): String {
            val pictureFile: File = getOutputMediaFile(context)
            try {
                val fos = FileOutputStream(pictureFile)
                image.compress(Bitmap.CompressFormat.JPEG, quality, fos)
                fos.close()
            } catch (e: FileNotFoundException) {
                Log.d(ContentValues.TAG, "File not found: " + e.message)
            } catch (e: IOException) {
                Log.d(ContentValues.TAG, "Error accessing file: " + e.message)
            }
            return pictureFile.absolutePath
        }

        private fun getOutputMediaFile(context: Context): File {
            val mediaStorageDir = File(
                (context.getExternalFilesDir(null).toString()
//                        +"/" + context.packageName
                        ) + "/images"
            )
            directory = mediaStorageDir.absolutePath

            if (!mediaStorageDir.exists()) {
                mediaStorageDir.mkdirs()
            }

            val timeStamp: String =
                SimpleDateFormat("dd_MM_yyyy_HHmmss", Locale.ENGLISH).format(Date())
            val mImageName = "MI_$timeStamp.jpg"
            return File(mediaStorageDir.path + File.separator + mImageName)
        }

        // Method to delete only images starting with "MI" or "CROP"
        fun deleteAllImages(context: Context) {
            // Construct the correct file path
            val folder = File(
                (context.getExternalFilesDir(null).toString()
//                        +"/" + context.packageName
                        ) + "/images"
            )///storage/emulated/0/Android/data/com.example.stampid/filescom.example.stampid/images
            Log.d("FileManager", "Directory: ${folder.absolutePath}")
            if (folder.exists() && folder.isDirectory) {
                val files = folder.listFiles()
                if (files != null) {
                    for (file in files) {
//                         Check if the file name starts with "MI" or "CROP"
                        if (file.isFile && (file.name.startsWith("MI") || file.name.startsWith("CROP"))) {
                            val deleted = file.delete()
                            Log.d("FileManager", "Deleted ${file.name}: $deleted")
                        }
                    }
                }
            } else {
                Log.e("FileManager", "Directory does not exist or is not a directory")
            }
        }

        fun renameImageFile(context: Context, originalFilePath: String, prefix: String = "collection_"): File? {
            // Tạo đối tượng File từ đường dẫn của file ban đầu
            val originalFile = File(originalFilePath)

            // Kiểm tra nếu file ban đầu tồn tại
            if (!originalFile.exists()) {
                Log.e("FileManager", "Original file does not exist: $originalFilePath")
                return null
            }

            // Tạo tên file mới với tiền tố (prefix)
            val newFileName = "$prefix${originalFile.name}"
            val newFile = File(originalFile.parent, newFileName)
            AppMemmory.currentImagePath = "${newFile.absolutePath}"
            Log.d("Image","Current Image Path: ${AppMemmory.currentImagePath}")

            // Đổi tên file
            return if (originalFile.renameTo(newFile)) {
                Log.d("FileManager", "File renamed to: ${newFile.absolutePath}")
                newFile
            } else {
                Log.e("FileManager", "File rename failed")
                null
            }
        }

    }
}