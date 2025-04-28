package com.afica.wallpaper.data.local.mappers

import com.afica.wallpaper.data.domain.WallpaperModel
import com.afica.wallpaper.data.local.entities.WallpaperEntity

fun WallpaperEntity.toModel(): WallpaperModel {
    return WallpaperModel(
        id = id,
        createdAt = createdAt,
        path = path,
        liked = liked,
        isUsed = isUsed,
        style = style
    )
}

fun WallpaperModel.toEntity(): WallpaperEntity {
    return WallpaperEntity(
        id = id,
        createdAt = createdAt,
        path = path,
        liked = liked,
        isUsed = isUsed,
        style = style
    )
}

// Extension để convert List<Entity> thành List<Model>
fun List<WallpaperEntity>.toModels(): List<WallpaperModel> {
    return map { it.toModel() }
}

// Extension để convert List<Model> thành List<Entity>
fun List<WallpaperModel>.toEntities(): List<WallpaperEntity> {
    return map { it.toEntity() }
}