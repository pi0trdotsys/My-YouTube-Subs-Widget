package com.devqube.mysubs.work

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.devqube.mysubs.data.AppLanguage
import com.devqube.mysubs.data.ConfigRepository
import com.devqube.mysubs.data.SyncProblem
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.WidgetLayout
import com.devqube.mysubs.data.YouTubeRepository
import com.devqube.mysubs.data.appDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Synchronizacja działa w tle, więc użytkownik może w jej trakcie zmienić ustawienia albo kanał. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SubsSyncWorkerTest {

    private val context = RuntimeEnvironment.getApplication()
    private val repo = ConfigRepository(context)
    private val notifications = context.getSystemService(NotificationManager::class.java)

    @Before
    fun chooseChannelA() = runBlocking {
        AppLanguage.setForTest(polish = true)
        shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        context.appDataStore.edit { it.clear() }
        repo.update { WidgetConfig(channelId = "A", apiKey = "klucz") }
    }

    @Test
    fun settingsChangedDuringTheSyncStay() = runBlocking {
        sync(subscribers = 100)

        sync(subscribers = 105) {
            repo.update { it.copy(layout = WidgetLayout.VERTICAL, bgColor = "#00FF00", notifyOnNewSub = false) }
        }

        val expected = WidgetConfig(
            count = 105,
            layout = WidgetLayout.VERTICAL,
            bgColor = "#00FF00",
            channelId = "A",
            apiKey = "klucz",
            channelTitle = "Kanał A",
            notifyOnNewSub = false,
        )
        assertEquals(expected, repo.get())
        assertEquals("powiadomienia właśnie wyłączono", emptyList<String>(), shownTitles())
    }

    @Test
    fun aNewChannelDoesNotLookLikeNewSubscribers() = runBlocking {
        sync(subscribers = 100)
        repo.update { it.copy(channelId = "B") }

        sync(subscribers = 5_000)
        assertEquals("pierwszy pomiar kanału B", emptyList<String>(), shownTitles())

        sync(subscribers = 5_001)
        assertEquals("prawdziwy przyrost", listOf("🎉 Nowy subskrybent!"), shownTitles())
    }

    @Test
    fun theNotificationSpeaksTheLanguageOfTheApp() = runBlocking {
        AppLanguage.setForTest(polish = false)
        sync(subscribers = 1_200)
        sync(subscribers = 1_205)
        assertEquals(listOf("🎉 +5 new subscribers!"), shownTitles())
        assertEquals("New subscribers", notifications.getNotificationChannel("new_subscriber").name)
        assertEquals("Kanał A now has 1,205 subscribers", shadowOf(notifications).allNotifications.single().extras.getString(Notification.EXTRA_TEXT))
    }

    @Test
    fun aResultOfThePreviousChannelIsDropped() = runBlocking {
        sync(subscribers = 100)

        sync(subscribers = 150) { repo.update { it.copy(channelId = "B") } }
        assertEquals("wybór kanału zostaje", "B", repo.get().channelId)
        assertEquals("licznik nie pochodzi już z kanału A", 100, repo.get().count)

        sync(subscribers = 5_000)
        assertEquals("Kanał B", repo.get().channelTitle)
        assertEquals(emptyList<String>(), shownTitles())
    }

    @Test
    fun aRefusedKeyIsExplainedAndNoNumberIsMadeUp() = runBlocking {
        assertNull("przed pierwszym pomiarem nie ma liczby", repo.countFlow.first())
        val refused = """{"error":{"code":400,"message":"API key not valid. Please pass a valid API key.","status":"INVALID_ARGUMENT"}}"""
        assertEquals("ponawianie nie naprawi klucza", ListenableWorker.Result.success(), run(answer(400, refused)))
        assertEquals(SyncProblem.KEY, repo.problemFlow.first())
        assertNull(repo.countFlow.first())

        repo.update { it.copy(apiKey = "poprawiony") }
        assertNull("o nowym kluczu jeszcze nic nie wiadomo", repo.problemFlow.first())
        sync(subscribers = 100)
        assertEquals(100L, repo.countFlow.first())
        assertNull(repo.problemFlow.first())
    }

    @Test
    fun everyReasonIsToldApart() = runBlocking {
        fun hidden(value: Boolean) = """{"items":[{"statistics":{"hiddenSubscriberCount":$value,"subscriberCount":"0"},"snippet":{"title":"Kanał"}}]}"""
        run(answer(200, """{"pageInfo":{"totalResults":0}}"""))
        assertEquals(SyncProblem.CHANNEL, repo.problemFlow.first())
        run(answer(200, hidden(true)))
        assertEquals(SyncProblem.HIDDEN, repo.problemFlow.first())
        run(answer(403, """{"error":{"errors":[{"reason":"quotaExceeded"}]}}"""))
        assertEquals(SyncProblem.LIMIT, repo.problemFlow.first())
        run(answer(403, """{"error":{"errors":[{"reason":"accessNotConfigured"}]}}"""))
        assertEquals(SyncProblem.KEY, repo.problemFlow.first())
        assertEquals("awarię YouTube warto ponowić", ListenableWorker.Result.retry(), run(answer(503, "")))
        assertEquals(SyncProblem.CONNECTION, repo.problemFlow.first())
        run(answer(200, hidden(false)))
        assertEquals("kanał bez subskrybentów to nie błąd", 0L, repo.countFlow.first())
    }

    /** Jedna synchronizacja z podstawioną odpowiedzią YouTube; [meanwhile] dzieje się w trakcie pobierania. */
    private suspend fun sync(subscribers: Long, meanwhile: suspend () -> Unit = {}) {
        val result = run { request ->
            runBlocking { meanwhile() }
            val channel = request.url.queryParameter("id")
            200 to """{"items":[{"statistics":{"subscriberCount":"$subscribers"},"snippet":{"title":"Kanał $channel"}}]}"""
        }
        assertEquals(ListenableWorker.Result.success(), result)
    }

    private fun answer(code: Int, body: String): (Request) -> Pair<Int, String> = { code to body }

    private suspend fun run(youTubeAnswers: (Request) -> Pair<Int, String>): ListenableWorker.Result {
        val youTube = OkHttpClient.Builder().addInterceptor { chain ->
            val (code, body) = youTubeAnswers(chain.request())
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("-")
                .body(body.toResponseBody())
                .build()
        }.build()
        val worker = TestListenableWorkerBuilder<SubsSyncWorker>(context)
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters) =
                    SubsSyncWorker(appContext, workerParameters, YouTubeRepository(youTube))
            })
            .build()
        return worker.doWork()
    }

    private fun shownTitles(): List<String> =
        shadowOf(notifications).allNotifications.map { it.extras.getString(Notification.EXTRA_TITLE).orEmpty() }
}
