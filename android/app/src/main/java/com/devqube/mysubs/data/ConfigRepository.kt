package com.devqube.mysubs.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** Współdzielony DataStore — używany zarówno przez aplikację, jak i widget/worker. */
val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "subs_config")

private val CONFIG_JSON = stringPreferencesKey("config_json")

/** Ostatnio zmierzona liczba subskrybentów bieżącego kanału; brak = jeszcze nie zmierzono. */
private val LAST_KNOWN_COUNT = longPreferencesKey("last_known_count")

/** Dlaczego ostatnia synchronizacja się nie udała; brak = udała się albo jeszcze jej nie było. */
private val LAST_PROBLEM = stringPreferencesKey("last_problem")

/** Zapisany wynik synchronizacji: ustawienia po zmianie i przyrost od poprzedniego pomiaru (0 przy pierwszym). */
data class SavedStats(val config: WidgetConfig, val gained: Long)

class ConfigRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val configFlow: Flow<WidgetConfig> = context.appDataStore.data.map(::decode)

    /** Liczba subskrybentów wybranego kanału albo null, dopóki YouTube jej nie podał. */
    val countFlow: Flow<Long?> = context.appDataStore.data.map { prefs ->
        prefs[LAST_KNOWN_COUNT]?.takeIf { decode(prefs).hasChannel }
    }

    val problemFlow: Flow<SyncProblem?> = context.appDataStore.data.map { prefs ->
        prefs[LAST_PROBLEM]?.let { name -> SyncProblem.entries.find { it.name == name } }?.takeIf { decode(prefs).hasChannel }
    }

    /** Zapamiętuje, dlaczego nie udało się sprawdzić kanału [checked]; po zmianie kanału albo klucza to już nieprawda. */
    suspend fun saveProblem(checked: WidgetConfig, problem: SyncProblem) {
        context.appDataStore.edit { prefs ->
            val current = decode(prefs)
            if (current.channelId == checked.channelId && current.apiKey == checked.apiKey) prefs[LAST_PROBLEM] = problem.name
        }
    }

    suspend fun get(): WidgetConfig = configFlow.first()

    /**
     * Zmienia ustawienia w jednej transakcji. [change] dostaje ostatnio zapisany stan, więc aplikacja
     * i synchronizacja w tle nie cofają sobie nawzajem zmian.
     */
    suspend fun update(change: (WidgetConfig) -> WidgetConfig) {
        context.appDataStore.edit { prefs ->
            val old = decode(prefs)
            val new = change(old)
            encode(prefs, new)
            // Liczba z poprzedniego kanału nie mówi nic o przyroście w nowym.
            if (new.channelId != old.channelId) prefs.remove(LAST_KNOWN_COUNT)
            if (new.channelId != old.channelId || new.apiKey != old.apiKey) prefs.remove(LAST_PROBLEM)
        }
    }

    /**
     * Zapisuje licznik i nazwę kanału [channelId], a resztę ustawień zostawia taką, jaka jest teraz.
     * Zwraca null i niczego nie zmienia, jeśli w trakcie pobierania wybrano inny kanał.
     */
    suspend fun saveStats(channelId: String, stats: ChannelStats): SavedStats? {
        var saved: SavedStats? = null
        context.appDataStore.edit { prefs ->
            val current = decode(prefs)
            if (current.channelId != channelId) return@edit
            val new = current.copy(
                count = stats.subscriberCount,
                channelTitle = stats.title.ifBlank { current.channelTitle },
            )
            val previous = prefs[LAST_KNOWN_COUNT] ?: 0L
            encode(prefs, new)
            prefs[LAST_KNOWN_COUNT] = stats.subscriberCount
            prefs.remove(LAST_PROBLEM)
            saved = SavedStats(new, gained = if (previous > 0) maxOf(0L, stats.subscriberCount - previous) else 0L)
        }
        return saved
    }

    private fun decode(prefs: Preferences): WidgetConfig =
        prefs[CONFIG_JSON]
            ?.let { runCatching { json.decodeFromString<WidgetConfig>(it) }.getOrNull() }
            ?: WidgetConfig()

    private fun encode(prefs: MutablePreferences, config: WidgetConfig) {
        prefs[CONFIG_JSON] = json.encodeToString(WidgetConfig.serializer(), config)
    }
}
