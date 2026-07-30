package com.devqube.mysubs.ui

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devqube.mysubs.data.ConfigRepository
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

    fun update(newConfig: WidgetConfig) {
        viewModelScope.launch {
            repo.save(newConfig)
            SubsWidget().updateAll(getApplication())
        }
    }

    fun applyPreset(preset: WidgetPreset) {
        val current = config.value
        update(
            current.copy(
                layout = preset.config.layout,
                showLabel = preset.config.showLabel,
                largeNumber = preset.config.largeNumber,
                background = preset.config.background,
                bgColor = preset.config.bgColor,
                textColor = preset.config.textColor,
                accentColor = preset.config.accentColor,
                usePreset = preset.id,
            ),
        )
    }

    /** Zapisuje ustawienia kanału i od razu odpytuje API. */
    fun saveChannel(channelId: String, apiKey: String, notify: Boolean) {
        update(config.value.copy(channelId = channelId.trim(), apiKey = apiKey.trim(), notifyOnNewSub = notify))
        WorkScheduler.ensureScheduled(getApplication())
        WorkScheduler.runOnce(getApplication())
    }

    fun refreshNow() {
        WorkScheduler.runOnce(getApplication())
    }
}
