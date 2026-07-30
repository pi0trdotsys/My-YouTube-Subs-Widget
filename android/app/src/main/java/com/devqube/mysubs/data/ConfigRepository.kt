package com.devqube.mysubs.data

import android.content.Context
import androidx.datastore.core.DataStore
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
private val LAST_KNOWN_COUNT = longPreferencesKey("last_known_count")

class ConfigRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val configFlow: Flow<WidgetConfig> = context.appDataStore.data.map { prefs ->
        prefs[CONFIG_JSON]
            ?.let { runCatching { json.decodeFromString<WidgetConfig>(it) }.getOrNull() }
            ?: WidgetConfig()
    }

    suspend fun get(): WidgetConfig = configFlow.first()

    suspend fun save(config: WidgetConfig) {
        context.appDataStore.edit { prefs ->
            prefs[CONFIG_JSON] = json.encodeToString(WidgetConfig.serializer(), config)
        }
    }

    /** Ostatnia liczba subskrybentów, do wykrywania przyrostu. 0 = jeszcze nie zmierzono. */
    suspend fun lastKnownCount(): Long = context.appDataStore.data.first()[LAST_KNOWN_COUNT] ?: 0L

    suspend fun setLastKnownCount(value: Long) {
        context.appDataStore.edit { it[LAST_KNOWN_COUNT] = value }
    }
}
