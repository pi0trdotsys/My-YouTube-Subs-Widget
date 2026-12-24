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
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.WidgetLayout
import com.devqube.mysubs.data.YouTubeRepository
import com.devqube.mysubs.data.appDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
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

    /** Jedna synchronizacja z podstawioną odpowiedzią YouTube; [meanwhile] dzieje się w trakcie pobierania. */
    private suspend fun sync(subscribers: Long, meanwhile: suspend () -> Unit = {}) {
        val youTube = OkHttpClient.Builder().addInterceptor { chain ->
            runBlocking { meanwhile() }
            val channel = chain.request().url.queryParameter("id")
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(
                    """{"items":[{"statistics":{"subscriberCount":"$subscribers"},"snippet":{"title":"Kanał $channel"}}]}"""
                        .toResponseBody(),
                )
                .build()
        }.build()
        val worker = TestListenableWorkerBuilder<SubsSyncWorker>(context)
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters) =
                    SubsSyncWorker(appContext, workerParameters, YouTubeRepository(youTube))
            })
            .build()
        assertEquals(ListenableWorker.Result.success(), worker.doWork())
    }

    private fun shownTitles(): List<String> =
        shadowOf(notifications).allNotifications.map { it.extras.getString(Notification.EXTRA_TITLE).orEmpty() }
}
