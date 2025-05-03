package com.afica.wallpaper.domain.usecase.loadall

import android.content.Context
import com.afica.wallpaper.data.domain.LiveWallpaperModel

import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LoadAllSillySmileUseCase @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<LoadAllSillySmileUseCase.Params, List<LiveWallpaperModel>>() {

    data class Params(
        val context: Context
    ) : Param()

    override fun execute(param: Params): Flow<List<LiveWallpaperModel>> {
        // Flow từ Room
        val dbFlow = repository.getAllLiveWallpapersFlow()

        return dbFlow.map { dbList ->
            val dbMap = dbList.associateBy { it.id }

            val assetList = loadSillySmilesFromAssets(param.context)

            assetList.map { model ->
                val dbModel = dbMap[model.id]
                model.copy(
                    liked = dbModel?.liked ?: false,
                    isUsed = dbModel?.isUsed ?: false
                )
            }
        }
    }



    fun loadSillySmilesFromAssets(context: Context) :List<LiveWallpaperModel> {
        val assetManager = context.assets
        val videoList = mutableListOf<LiveWallpaperModel>()

        try {
            val videoFiles = assetManager.list("video") ?: emptyArray()
            for (fileName in videoFiles) {
                if (fileName.endsWith(".mp4", ignoreCase = true)) {
                    val videoPath = "video/$fileName"
                    videoList.add(
                        LiveWallpaperModel(
                            id = fileName,
                            path = videoPath,
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return videoList
    }


}