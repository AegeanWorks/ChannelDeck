package com.m3u.data.parser.xtream

import com.m3u.data.api.OkhttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import javax.inject.Inject

internal class XtreamParserImpl @Inject constructor(
	@OkhttpClient(true) okHttpClient: OkHttpClient,
) : XtreamParser {
	private val delegate = dev.oxyroid.parser.xtream.XtreamParserImpl(okHttpClient)

	override suspend fun getSeriesInfoOrThrow(
		input: XtreamInput,
		seriesId: Int,
	): XtreamChannelInfo = delegate.getSeriesInfoOrThrow(input, seriesId)

	override fun parse(input: XtreamInput): Flow<XtreamData> =
		delegate.parse(input)
			.asFlow()
			.flowOn(Dispatchers.IO)

	override suspend fun getInfo(input: XtreamInput): XtreamInfo = delegate.getInfo(input)

	override suspend fun getXtreamOutput(input: XtreamInput): XtreamOutput {
		// Validate connectivity and credentials before staging a replacement.
		// The underlying parser treats HTTP failures on category requests as
		// empty lists, so an unreachable server must fail fast here instead of
		// wiping existing channels.
		val info = delegate.getInfo(input)
		val status = info.userInfo.status?.trim()
		val username = info.userInfo.username?.trim()
		val accountActive = status.equals("Active", ignoreCase = true) ||
			(status.isNullOrEmpty() && !username.isNullOrBlank())
		check(accountActive) {
			"Xtream account is not active."
		}
		return delegate.getXtreamOutput(input, info)
	}
}