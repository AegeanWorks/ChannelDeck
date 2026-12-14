package com.m3u.smartphone

import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.request.CachePolicy
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response

object AppImageLoader {

    val userAgent: String
        get() = "ChannelDeck/${BuildConfig.VERSION_NAME} (Android ${Build.VERSION.RELEASE})"

    fun build(context: android.content.Context): ImageLoader = ImageLoader.Builder(context)
        .okHttpClient {
            OkHttpClient.Builder()
                .addInterceptor(UserAgentInterceptor)
                .build()
        }
        .crossfade(true)
        .diskCachePolicy(CachePolicy.ENABLED)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .build()

    private object UserAgentInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
                .newBuilder()
                .header("User-Agent", userAgent)
                .build()
            return chain.proceed(request)
        }
    }
}
