package com.clothesdesign.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

class App : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    /**
     * 低配机优化：限制图片内存/磁盘缓存，关闭淡入动画，
     * 避免大图占用过多内存导致卡顿。
     */
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .memoryCache {
            MemoryCache.Builder(this)
                .maxSizePercent(0.15)   // 最多占用 15% 可用内存
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve("image_cache"))
                .maxSizeBytes(32L * 1024 * 1024)   // 磁盘缓存上限 32MB
                .build()
        }
        .crossfade(false)
        .build()

    companion object {
        lateinit var instance: App
            private set
    }
}
