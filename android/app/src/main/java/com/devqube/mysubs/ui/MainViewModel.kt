package com.devqube.mysubs.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devqube.mysubs.data.ConfigRepository
import com.devqube.mysubs.data.SyncProblem
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.WidgetPreset
import com.devqube.mysubs.widget.SubsWidget
import com.devqube.mysubs.work.WorkScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ConfigRepository(app)

    val config: StateFlow<WidgetConfig> = repo.configFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WidgetConfig(),
    )

    /** Prawdziwa liczba z YouTube; null, dopóki jej nie ma. */
    val count: StateFlow<Long?> = repo.countFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val problem: StateFlow<SyncProblem?> = repo.problemFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Zapisuje sam wygląd: licznik i kanał mogły się zmienić, odkąd ekran je wczytał. */
    fun update(newConfig: WidgetConfig) {
        viewModelScope.launch { save { it.withLookOf(newConfig) } }
    }

    fun applyPreset(preset: WidgetPreset) = update(preset.config)

    /** Zapisuje ustawienia kanału i od razu odpytuje API. */
    fun saveChannel(channelId: String, apiKey: String, notify: Boolean) {
        viewModelScope.launch {
            save { it.copy(channelId = channelId.trim(), apiKey = apiKey.trim(), notifyOnNewSub = notify) }
            // Dopiero po zapisie, inaczej synchronizacja mogłaby jeszcze wczytać poprzedni kanał.
            WorkScheduler.ensureScheduled(getApplication())
            WorkScheduler.runOnce(getApplication())
        }
    }

    private suspend fun save(change: (WidgetConfig) -> WidgetConfig) {
        repo.update(change)
        SubsWidget().updateAll(getApplication())
    }

    fun refreshNow() {
        WorkScheduler.runOnce(getApplication())
    }
}
