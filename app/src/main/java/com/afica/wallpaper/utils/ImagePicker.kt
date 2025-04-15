package com.afica.wallpaper.utils


import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.afica.wallpaper.data.database.AppMemmory
import com.afica.wallpaper.data.database.AppMemmory.currentImageGalleryPath
import com.yalantis.ucrop.UCrop
import java.io.File

class ImagePicker {
    private var onImagePickedCallback: ((String) -> Unit)? = null


    private var pickMedia: ActivityResultLauncher<PickVisualMediaRequest>? = null
    private var cropImageResult: ActivityResultLauncher<List<Uri>>? = null

    constructor(activity: ComponentActivity) {
        pickMedia =
            activity.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                handleImagePicked(activity, uri)
            }
        cropImageResult = activity.registerForActivityResult(uCropContract) { uri ->
            handleCroppedImage(uri)
        }
    }

    constructor(fragment: Fragment) {
        pickMedia =
            fragment.registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                handleImagePicked(fragment.requireContext(), uri)
            }
        cropImageResult = fragment.registerForActivityResult(uCropContract) { uri ->
            handleCroppedImage(uri)
        }
    }

    fun pickImage(onImagePicked: (String) -> Unit) {
        onImagePickedCallback = onImagePicked
        pickMedia?.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun handleImagePicked(context: Context, uri: Uri?) {
        if (uri != null) {
            val file = FileManager.saveImageToExternalDir(uri, context, "jpg")
            val path = file.toString()
            val output =
                File(FileManager.directory, "CROP_${System.currentTimeMillis()}.jpg").toUri()
            cropImageResult?.launch(listOf(uri, output))
        }
    }

    private fun handleCroppedImage(uri: Uri) {
        if (uri != Uri.EMPTY) {
            val path = uri.path ?: ""
            AppMemmory.currentImagePath = path
            currentImageGalleryPath = path
            onImagePickedCallback?.invoke(path)
        }
    }

    private val uCropContract = object : ActivityResultContract<List<Uri>, Uri>() {
        override fun createIntent(context: Context, input: List<Uri>): Intent {
            val uCrop = UCrop.of(input[0], input[1])
                .withOptions(UCrop.Options().apply {
                    setFreeStyleCropEnabled(true) // Cho phép cắt tự do
                })
            return uCrop.getIntent(context)
        }

        override fun parseResult(resultCode: Int, intent: Intent?): Uri {
            return intent?.let { UCrop.getOutput(it) ?: Uri.EMPTY } ?: Uri.EMPTY
        }
    }

}

