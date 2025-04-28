package com.afica.wallpaper.data.mappers

import com.afica.wallpaper.data.domain.DoubleWallpaperModel
import com.afica.wallpaper.data.local.entities.DoubleWallpaperEntity

fun DoubleWallpaperEntity.toModel(): DoubleWallpaperModel {
    return DoubleWallpaperModel(
        id = id,
        createdAt = createdAt,
        lockScreenPath = lockScreenPath,
        homeScreenPath = homeScreenPath,
        liked = liked,
        isUsed = isUsed
    )
}

fun DoubleWallpaperModel.toEntity(): DoubleWallpaperEntity {
    return DoubleWallpaperEntity(
        id = id,
        createdAt = createdAt,
        lockScreenPath = lockScreenPath,
        homeScreenPath = homeScreenPath,
        liked = liked,
        isUsed = isUsed
    )
}

// Extension để convert List<Entity> thành List<Model>
fun List<DoubleWallpaperEntity>.toModels(): List<DoubleWallpaperModel> {
    return map { it.toModel() }
}

// Extension để convert List<Model> thành List<Entity>
fun List<DoubleWallpaperModel>.toEntities(): List<DoubleWallpaperEntity> {
    return map { it.toEntity() }
}