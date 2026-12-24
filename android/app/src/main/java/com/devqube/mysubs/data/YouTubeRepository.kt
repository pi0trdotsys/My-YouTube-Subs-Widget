package com.devqube.mysubs.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

data class ChannelStats(val subscriberCount: Long, val title: String)

/** Pobiera statystyki kanału z YouTube Data API v3. */
class YouTubeRepository(
    private val client: OkHttpClient = defaultClient,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchStats(channelId: String, apiKey: String): Result<ChannelStats> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://www.googleapis.com/youtube/v3/channels" +
                    "?part=statistics,snippet&id=$channelId&key=$apiKey"
                val request = Request.Builder().url(url).build()

                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        throw IOException("YouTube API ${response.code}: $body")
                    }
                    val parsed = json.decodeFromString<ChannelListResponse>(body)
                    val item = parsed.items?.firstOrNull()
                        ?: throw IOException(tr("Nie znaleziono kanału o id=$channelId", "No channel with id=$channelId"))
                    ChannelStats(
                        subscriberCount = item.statistics?.subscriberCount?.toLongOrNull() ?: 0L,
                        title = item.snippet?.title.orEmpty(),
                    )
                }
            }
        }

    companion object {
        private val defaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
        }
    }
}

@Serializable
private data class ChannelListResponse(val items: List<ChannelItem>? = null)

@Serializable
private data class ChannelItem(
    val statistics: Statistics? = null,
    val snippet: Snippet? = null,
)

@Serializable
private data class Statistics(val subscriberCount: String? = null)

@Serializable
private data class Snippet(val title: String? = null)
