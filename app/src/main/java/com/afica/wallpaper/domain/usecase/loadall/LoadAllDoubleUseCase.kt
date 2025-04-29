package com.afica.wallpaper.domain.usecase.loadall

import android.content.Context
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.UseCaseFlow.Param
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LoadAllDoubleUseCase @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<LoadAllDoubleUseCase.Params, List<DoubleWallpaperModel>>() {

    data class Params(
        val context: Context
    ) : Param()

    override fun execute(param: Params): Flow<List<DoubleWallpaperModel>> {
        // Flow từ Room
        val dbFlow = repository.getAllDoubleWallpapersFlow()

        return dbFlow.map { dbList ->
            val dbMap = dbList.associateBy { it.id }

            val assetList = loadDoubleWallpaperFromAssets(param.context)

            assetList.map { model ->
                val dbModel = dbMap[model.id]
                model.copy(
                    liked = dbModel?.liked ?: false,
                    isUsed = dbModel?.isUsed ?: false
                )
            }
        }
    }



    fun loadDoubleWallpaperFromAssets(context: Context) : List<DoubleWallpaperModel>{

        val assetManager = context.assets
        val wallpaperList = mutableListOf<DoubleWallpaperModel>()

        try {
            val lsFiles = mutableListOf<String>()
            val hsFiles = mutableListOf<String>()

            // Lấy tất cả file trong thư mục doublewallpaper
            val allFiles = assetManager.list("doublewallpaper") ?: emptyArray()

            // Phân loại file ls và hs
            for (file in allFiles) {
                if (file.startsWith("ls")) {
                    lsFiles.add(file)
                } else if (file.startsWith("hs")) {
                    hsFiles.add(file)
                }
            }

            // Sắp xếp đúng theo số thứ tự để khớp cặp
            lsFiles.sortBy { getNumberFromFileName(it) }
            hsFiles.sortBy { getNumberFromFileName(it) }

            // Kết hợp thành các cặp DoubleWallpaperModel
            val pairCount = minOf(lsFiles.size, hsFiles.size)
            for (i in 0 until pairCount) {
                val lockPath = "file:///android_asset/doublewallpaper/${lsFiles[i]}"
                val homePath = "file:///android_asset/doublewallpaper/${hsFiles[i]}"
                wallpaperList.add(DoubleWallpaperModel(id = lsFiles[i] + hsFiles[i],lockScreenPath = lockPath, homeScreenPath = homePath))
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return wallpaperList
    }

    // Hàm phụ để lấy số từ tên file "ls (1).jpg"
    private fun getNumberFromFileName(fileName: String): Int {
        val regex = "\\((\\d+)\\)".toRegex()
        val match = regex.find(fileName)
        return match?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }


}

