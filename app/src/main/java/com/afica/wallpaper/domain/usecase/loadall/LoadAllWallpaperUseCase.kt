package com.afica.wallpaper.domain.usecase.loadall

import android.content.Context
import android.content.res.AssetManager
import com.afica.wallpaper.data.domain.WallpaperModel

import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.domain.usecase.UseCaseFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LoadAllWallpaperUseCase @Inject constructor(
    private val repository: AppRepository
) : UseCaseFlow<LoadAllWallpaperUseCase.Params, List<WallpaperModel>>() {

    data class Params(
        val context: Context
    ) : Param()

    override fun execute(param: Params): Flow<List<WallpaperModel>> {
        // Flow từ Room
        val dbFlow = repository.getAllWallpapersFlow()

        return dbFlow.map { dbList ->
            val dbMap = dbList.associateBy { it.id }

            val assetList = loadImagesFromAssets(param.context)

            assetList.map { model ->
                val dbModel = dbMap[model.id]
                model.copy(
                    liked = dbModel?.liked ?: false,
                    isUsed = dbModel?.isUsed ?: false
                )
            }
        }
    }



    fun loadImagesFromAssets(context: Context) :List<WallpaperModel>{


        val assetManager: AssetManager = context.assets
        val wallpaperList = mutableListOf<WallpaperModel>()
        val stylesSet = mutableSetOf<String>()

        try {
            val styleFolders = assetManager.list("wallpaper") ?: emptyArray()
            for (folder in styleFolders) {
                val imageFiles = assetManager.list("wallpaper/$folder") ?: continue
                val styleName = folder.replaceFirstChar { it.uppercaseChar() }
                stylesSet.add(styleName)

                for (fileName in imageFiles) {
//                    if (fileName.endsWith(".webp", true)) {
                    val path = "file:///android_asset/wallpaper/$folder/$fileName"
                    wallpaperList.add(
                        WallpaperModel(
                            id = fileName,
                            path = path,
                            style = styleName
                        )
                    )
//                    }
                }
            }


        } catch (e: Exception) {
            e.printStackTrace()

        }

        return wallpaperList
    }


}
