package com.m3u.data.parser

import com.m3u.data.api.SYNTHETIC_NETWORK_FAILURE_CODE
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import kotlinx.serialization.json.decodeToSequence
import okhttp3.OkHttpClient
import okhttp3.Request

class ParserUtils(
    val json: Json,
    val okHttpClient: OkHttpClient,
) {
    @OptIn(ExperimentalSerializationApi::class)
    suspend inline fun <reified T> newCall(url: String): T? = withContext(Dispatchers.IO) {
        okHttpClient.newCall(
            Request.Builder().url(url).build()
        )
            .execute()
            .use { response ->
                if (!response.isSuccessful) return@withContext null
                response.body?.byteStream()?.use { input ->
                    json.decodeFromStream<T>(input)
                }
            }
    }

    @OptIn(ExperimentalSerializationApi::class)
    suspend inline fun <reified T> newCallOrThrow(url: String): T =
        withContext(Dispatchers.IO) {
            okHttpClient.newCall(
                Request.Builder().url(url).build()
            )
                .execute()
                .use { response ->
                    if (response.code == SYNTHETIC_NETWORK_FAILURE_CODE) {
                        throw IOException("Network request failed")
                    }
                    check(response.isSuccessful) { "Request failed: ${response.code}" }
                    response.body?.byteStream()?.use { input ->
                        json.decodeFromStream<T>(input)
                    } ?: error("Empty response body")
                }
        }

    @OptIn(ExperimentalSerializationApi::class)
    inline fun <reified T> newSequenceCall(url: String): Sequence<T> = sequence {
        okHttpClient.newCall(
            Request.Builder().url(url).build()
        )
            .execute()
            .use { response ->
                if (!response.isSuccessful) return@use
                response.body?.byteStream()?.use { input ->
                    json.decodeToSequence<T>(input).forEach { item ->
                        yield(item)
                    }
                }
            }
    }
}