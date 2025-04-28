package com.afica.wallpaper.data.local.mappers

import com.afica.wallpaper.data.domain.LiveWallpaperModel
import com.afica.wallpaper.data.local.entities.LiveWallpaperEntity

fun LiveWallpaperEntity.toModel(): LiveWallpaperModel {
    return LiveWallpaperModel(
        id = id,
        createdAt = createdAt,
        path = path,
        thumbnailPath = thumbnailPath,
        isPlaying = isPlaying,
        liked = liked,
        isUsed = isUsed
    )
}

fun LiveWallpaperModel.toEntity(): LiveWallpaperEntity {
    return LiveWallpaperEntity(
        id = id,
        createdAt = createdAt,
        path = path,
        thumbnailPath = thumbnailPath,
        isPlaying = isPlaying,
        liked = liked,
        isUsed = isUsed
    )
}

// Extension để convert List<Entity> thành List<Model>
fun List<LiveWallpaperEntity>.toModels(): List<LiveWallpaperModel> {
    return map { it.toModel() }
}

// Extension để convert List<Model> thành List<Entity>
fun List<LiveWallpaperModel>.toEntities(): List<LiveWallpaperEntity> {
    return map { it.toEntity() }
}