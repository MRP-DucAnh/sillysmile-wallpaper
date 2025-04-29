package com.afica.wallpaper.domain.usecase.loaddatahome

import android.content.Context
import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import com.afica.wallpaper.domain.usecase.UseCaseFlow.Param

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LoadHomeDoubleUseCase  @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<LoadHomeDoubleUseCase.Params, List<DoubleWallpaperModel>>() {

    data class Params(
        val context: Context,
        val numberOfItems: Int,
        val isRandom: Boolean
    ) : Param()

    override fun execute(param: Params): Flow<List<DoubleWallpaperModel>> {
        // Flow từ Room
        val dbFlow = repository.getAllDoubleWallpapersFlow()

        return dbFlow.map { dbList ->
            val dbMap = dbList.associateBy { it.id }

            val assetList = loadDoubleWallpapersFromAssets(param.context, param.numberOfItems, param.isRandom)

            assetList.map { model ->
                val dbModel = dbMap[model.id]
                model.copy(
                    liked = dbModel?.liked ?: false,
                    isUsed = dbModel?.isUsed ?: false
                )
            }
        }
    }

    private fun loadDoubleWallpapersFromAssets(context: Context, numberOfItems: Int, isRandom: Boolean): List<DoubleWallpaperModel> {
        val assetManager = context.assets
        val wallpaperList = mutableListOf<DoubleWallpaperModel>()

        val lsFiles = mutableListOf<String>()
        val hsFiles = mutableListOf<String>()

        try {
            val allFiles = assetManager.list("doublewallpaper") ?: return emptyList()

            for (file in allFiles) {
                if (file.startsWith("ls")) lsFiles.add(file)
                else if (file.startsWith("hs")) hsFiles.add(file)
            }

            lsFiles.sortBy { getNumberFromFileName(it) }
            hsFiles.sortBy { getNumberFromFileName(it) }

            val pairCount = minOf(lsFiles.size, hsFiles.size)
            for (i in 0 until pairCount) {
                val lockPath = "file:///android_asset/doublewallpaper/${lsFiles[i]}"
                val homePath = "file:///android_asset/doublewallpaper/${hsFiles[i]}"
                wallpaperList.add(
                    DoubleWallpaperModel(
                        id = lsFiles[i] + hsFiles[i],
                        lockScreenPath = lockPath,
                        homeScreenPath = homePath
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return if (isRandom) wallpaperList.shuffled().take(numberOfItems) else wallpaperList.take(numberOfItems)
    }

    private fun getNumberFromFileName(fileName: String): Int {
        val regex = "\\((\\d+)\\)".toRegex()
        val match = regex.find(fileName)
        return match?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }
}