package com.m3u.tv

import android.content.Context
import android.os.Build
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.SuccessResult
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.util.concurrent.TimeUnit

object AppImageLoader {

    private const val LOGO_DISK_CACHE_DIR = "channel_logos"
    private const val LOGO_DISK_CACHE_MAX_BYTES = 32L * 1024L * 1024L
    private const val LOGO_PREFETCH_MAX_PX = 160
    private const val LOGO_PREFETCH_LIMIT = 200
    private const val LOGO_PREFETCH_MEMORY_LIMIT = 400

    val userAgent: String
        get() = "ChannelDeck/${BuildConfig.VERSION_NAME} (https://github.com/AegeanWorks/ChannelDeck; Android ${Build.VERSION.RELEASE})"

    fun build(context: Context): ImageLoader = ImageLoader.Builder(context)
        .okHttpClient {
            OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .addInterceptor(LogoHeadersInterceptor)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(context.cacheDir.resolve(LOGO_DISK_CACHE_DIR))
                .maxSizeBytes(LOGO_DISK_CACHE_MAX_BYTES)
                .build()
        }
        .memoryCache {
            MemoryCache.Builder(context)
                .maxSizePercent(0.20)
                .build()
        }
        .crossfade(true)
        .diskCachePolicy(CachePolicy.ENABLED)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .respectCacheHeaders(false)
        .build()

    private val inFlightUrls = mutableSetOf<String>()
    private val prefetchedUrls = linkedSetOf<String>()

    @Synchronized
    fun prefetchLogos(context: Context, urls: Collection<String>) {
        val appContext = context.applicationContext
        val loader = Coil.imageLoader(appContext)
        urls.asSequence()
            .map(String::trim)
            .filter(String::isNotEmpty)
            .distinct()
            .filter { url -> url !in prefetchedUrls && inFlightUrls.add(url) }
            .take(LOGO_PREFETCH_LIMIT)
            .forEach { url ->
                val request = ImageRequest.Builder(appContext)
                    .data(url)
                    .size(LOGO_PREFETCH_MAX_PX, LOGO_PREFETCH_MAX_PX)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .listener(object : ImageRequest.Listener {
                        override fun onSuccess(
                            request: ImageRequest,
                            result: SuccessResult
                        ) {
                            markPrefetched(url)
                        }

                        override fun onError(
                            request: ImageRequest,
                            result: ErrorResult
                        ) {
                            forgetPrefetch(url)
                        }

                        override fun onCancel(request: ImageRequest) {
                            forgetPrefetch(url)
                        }
                    })
                    .build()
                loader.enqueue(request)
            }
    }

    @Synchronized
    private fun markPrefetched(url: String) {
        inFlightUrls.remove(url)
        prefetchedUrls.add(url)
        while (prefetchedUrls.size > LOGO_PREFETCH_MEMORY_LIMIT) {
            val oldest = prefetchedUrls.first()
            prefetchedUrls.remove(oldest)
        }
    }

    @Synchronized
    private fun forgetPrefetch(url: String) {
        inFlightUrls.remove(url)
    }

    private object LogoHeadersInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
                .newBuilder()
                .header("User-Agent", userAgent)
                .header("Accept", "image/webp,image/png,image/jpeg,image/*;q=0.8")
                .build()
            return chain.proceed(request)
        }
    }
}
