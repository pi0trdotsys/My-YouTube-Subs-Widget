package com.devqube.mysubs

import android.app.Application
import android.content.res.Configuration
import androidx.glance.appwidget.updateAll
import com.devqube.mysubs.data.AppLanguage
import com.devqube.mysubs.notify.Notifications
import com.devqube.mysubs.widget.SubsWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/** Pilnuje języka: startuje razem z aplikacją, widgetem i sprawdzaniem w tle, więc każde z nich mówi tak samo. */
class MySubsApp : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        AppLanguage.refresh(this)
        // Zmiana języka od razu dotyczy też widgetu i nazwy powiadomień.
        scope.launch {
            AppLanguage.polish.drop(1).collect {
                Notifications.ensureChannel(this@MySubsApp)
                runCatching { SubsWidget().updateAll(this@MySubsApp) }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        AppLanguage.refresh(this)
    }
}
