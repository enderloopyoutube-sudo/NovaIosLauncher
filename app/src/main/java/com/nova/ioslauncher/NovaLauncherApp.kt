package com.nova.ioslauncher

import android.app.Application
import androidx.room.Room
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.nova.ioslauncher.data.AppRepository
import com.nova.ioslauncher.data.NovaDatabase
import com.nova.ioslauncher.data.PreferencesRepository

class NovaLauncherApp : Application(), ImageLoaderFactory {

    lateinit var database: NovaDatabase
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var appRepository: AppRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            this,
            NovaDatabase::class.java,
            "nova_launcher.db"
        ).fallbackToDestructiveMigration().build()
        preferencesRepository = PreferencesRepository(this)
        appRepository = AppRepository(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.18)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("nova_image_cache"))
                    .maxSizePercent(0.03)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
