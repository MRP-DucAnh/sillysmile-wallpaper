package com.afica.wallpaper.domain.usecase

import kotlinx.coroutines.flow.Flow

abstract class UseCaseFlow<in P : UseCaseFlow.Param, R> {
    abstract fun execute(param: P): Flow<R>

    open class Param
}