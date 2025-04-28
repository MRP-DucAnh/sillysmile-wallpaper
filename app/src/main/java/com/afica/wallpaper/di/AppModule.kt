package com.afica.wallpaper.di

import android.content.Context
import android.content.SharedPreferences
import com.afica.wallpaper.BuildConfig
import androidx.preference.PreferenceManager
import androidx.room.Room
import com.afica.wallpaper.data.local.database.AppDatabase
import com.afica.wallpaper.data.repository.AppRepository
import com.afica.wallpaper.utils.FirebaseConfigManager
import com.afica.wallpaper.utils.SpManager


import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object AppModule {
    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext appContext: Context): SharedPreferences {
        return PreferenceManager.getDefaultSharedPreferences(appContext)
    }

    @Provides
    @Singleton
    fun provideSpManager(@ApplicationContext context: Context): SpManager {
        return SpManager.getInstance(context)
    }


    @Provides
    @Singleton
    fun provideFirebaseConfigManager(): FirebaseConfigManager {
        return FirebaseConfigManager()
    }

    @Provides
    @Singleton
    fun provideAppdatabase(@ApplicationContext context: Context) : AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "app-database")
            //     .addMigrations(MIGRATION_1_2)
//            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideAppRepository(appDatabase: AppDatabase) : AppRepository {
        return AppRepository(
            appDatabase.wallpaperDao(),appDatabase.liveWallpaperDao(),appDatabase.doubleWallpaperDao()
        )
    }
}


//    @Provides
//    @Singleton
//    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
//        return Room.databaseBuilder(
//            context,
//            AppDatabase::class.java,
//            AppDatabase.DATABASE_NAME
//        ).build()
//    }

