package com.afica.wallpaper.domain.usecase.loadall

import android.content.Context
import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.data.repository.AppRepository
import javax.inject.Inject

class LoadAllWallpaperUseCase @Inject constructor(
    private val repository: AppRepository
) {
//    suspend operator fun invoke(context: Context, maxImages: Int): List<WallpaperModel> {
//        val assetManager = context.assets
//        val allWallpapers = mutableListOf<WallpaperModel>()
//
//        val styleFolders = assetManager.list("wallpaper") ?: emptyArray()
//        for (folder in styleFolders) {
//            val files = assetManager.list("wallpaper/$folder") ?: continue
//            for (file in files) {
//                if (file.endsWith(".webp", true)) {
//                    val path = "file:///android_asset/wallpaper/$folder/$file"
//                    val style = folder.replaceFirstChar { it.uppercaseChar() }
//                    allWallpapers.add(WallpaperModel(id = file, path = path, style = style))
//                }
//            }
//        }
//
//        // Random và giới hạn số lượng
//        val selectedWallpapers = allWallpapers.shuffled().take(maxImages)
//
//        // Lấy danh sách liked và isUsed từ DB
//        val likedIds = repository.getLikedWallpaperIds() // Trả về List<String>
//        val usedId = repository.getUsedWallpaperId() // Trả về String?
//
//        return selectedWallpapers.map {
//            it.copy(
//                liked = it.id in likedIds,
//                isUsed = it.id == usedId
//            )
//        }
//    }
}
