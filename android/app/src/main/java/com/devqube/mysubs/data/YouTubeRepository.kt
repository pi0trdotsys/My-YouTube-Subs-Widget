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

/** Powód, dla którego nie ma liczby subskrybentów, opisany tak, żeby było wiadomo, co poprawić. */
enum class SyncProblem {
    KEY, CHANNEL, HIDDEN, LIMIT, CONNECTION;

    val text: String
        get() = when (this) {
            KEY -> tr(
                "YouTube nie przyjął klucza API. Sprawdź, czy jest wpisany w całości i czy w Google Cloud włączono YouTube Data API v3.",
                "YouTube did not accept the API key. Check that it is complete and that YouTube Data API v3 is on in Google Cloud.",
            )
            CHANNEL -> tr(
                "YouTube nie zna kanału o tym ID. Powinno zaczynać się od „UC”.",
                "YouTube knows no channel with this ID. It should start with “UC”.",
            )
            HIDDEN -> tr(
                "Ten kanał ukrywa liczbę subskrybentów.",
                "This channel hides its number of subscribers.",
            )
            LIMIT -> tr(
                "Dzienny limit zapytań tego klucza się skończył. Liczba odświeży się jutro.",
                "This key has used up its daily limit. The number will refresh tomorrow.",
            )
            CONNECTION -> tr(
                "Nie udało się połączyć z YouTube. Aplikacja spróbuje ponownie.",
                "Could not reach YouTube. The app will try again.",
            )
        }
}

class SyncException(val problem: SyncProblem, message: String) : IOException(message)

/** Kod odpowiedzi YouTube → powód. O limicie i o złym kluczu mówi ten sam kod 403, więc rozstrzyga treść. */
internal fun problemOf(code: Int, body: String): SyncProblem = when {
    code == 429 || "quotaExceeded" in body || "rateLimitExceeded" in body || "dailyLimitExceeded" in body -> SyncProblem.LIMIT
    code in 400..403 -> SyncProblem.KEY
    code == 404 -> SyncProblem.CHANNEL
    else -> SyncProblem.CONNECTION
}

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
                        throw SyncException(problemOf(response.code, body), "YouTube API ${response.code}: $body")
                    }
                    val parsed = json.decodeFromString<ChannelListResponse>(body)
                    val item = parsed.items?.firstOrNull()
                        ?: throw SyncException(SyncProblem.CHANNEL, "No channel with id=$channelId")
                    if (item.statistics?.hiddenSubscriberCount == true) throw SyncException(SyncProblem.HIDDEN, "Hidden count")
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
private data class Statistics(val subscriberCount: String? = null, val hiddenSubscriberCount: Boolean = false)

@Serializable
private data class Snippet(val title: String? = null)
