package com.devqube.mysubs.widget

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.glance.ExperimentalGlanceApi
import androidx.glance.appwidget.runComposition
import com.devqube.mysubs.data.AppLanguage
import com.devqube.mysubs.data.ChannelStats
import com.devqube.mysubs.data.ConfigRepository
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.appDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Raz narysowany widget działa jeszcze blisko minutę i w tym czasie `update()` nie uruchamia `provideGlance`
 * od nowa. Zmiany z tej minuty musi więc zauważyć sam.
 */
@OptIn(ExperimentalGlanceApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SubsWidgetTest {

    private val context = RuntimeEnvironment.getApplication()
    private val repo = ConfigRepository(context)

    @Before
    fun start() = runBlocking {
        AppLanguage.setForTest(polish = true)
        context.appDataStore.edit { it.clear() }
        repo.update { WidgetConfig(channelId = "A", apiKey = "klucz") }
    }

    @Test
    fun aCountSavedAfterTheFirstDrawingIsShown() = runBlocking {
        repo.saveStats("A", ChannelStats(100, "Kanał A"))
        val shown = withTimeoutOrNull(10_000) {
            SubsWidget().runComposition(context, sizes = listOf(DpSize(250.dp, 110.dp)))
                .map { textsOf(it) }
                .onEach { if ("100" in it) repo.saveStats("A", ChannelStats(105, "Kanał A")) }
                .first { "105" in it }
        }
        assertNotNull("widget dalej pokazuje poprzednią liczbę", shown)
    }

    @Test
    fun withoutANumberFromYouTubeTheWidgetSaysSo() = runBlocking {
        for (config in listOf(WidgetConfig(channelId = "A", apiKey = "zły klucz"), WidgetConfig())) {
            repo.update { config }
            val texts = withTimeoutOrNull(10_000) {
                SubsWidget().runComposition(context, sizes = listOf(DpSize(250.dp, 110.dp))).map { textsOf(it) }.first()
            }
            assertEquals(listOf("—", "Sprawdź kanał w aplikacji"), texts)
        }
    }

    private fun textsOf(widget: RemoteViews): List<String> = textsOf(widget.apply(context, FrameLayout(context)))

    private fun textsOf(view: View): List<String> = when (view) {
        is TextView -> listOf(view.text.toString())
        is ViewGroup -> (0 until view.childCount).flatMap { textsOf(view.getChildAt(it)) }
        else -> emptyList()
    }
}
