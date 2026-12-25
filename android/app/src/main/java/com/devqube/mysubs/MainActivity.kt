package com.devqube.mysubs

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devqube.mysubs.data.AppLanguage
import com.devqube.mysubs.notify.Notifications
import com.devqube.mysubs.ui.MainScreen
import com.devqube.mysubs.ui.MainViewModel
import com.devqube.mysubs.ui.theme.MyYouTubeSubsTheme
import com.devqube.mysubs.update.AppUpdater
import com.devqube.mysubs.update.UpdateHost
import com.devqube.mysubs.update.UpdateTexts
import com.devqube.mysubs.work.WorkScheduler

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* wynik nieistotny */ }

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(AppLanguage.wrap(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        showAppSplash()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppLanguage.refresh(this)

        Notifications.ensureChannel(this)
        WorkScheduler.ensureScheduled(this)
        AppUpdater.start(application)
        maybeRequestNotificationPermission()

        setContent {
            MyYouTubeSubsTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val vm: MainViewModel = viewModel()
                    val config by vm.config.collectAsState()
                    val count by vm.count.collectAsState()
                    val problem by vm.problem.collectAsState()
                    MainScreen(
                        config = config,
                        count = count,
                        problem = problem,
                        onChange = vm::update,
                        onApplyPreset = vm::applyPreset,
                        onSaveChannel = vm::saveChannel,
                        onRefreshNow = vm::refreshNow,
                    )
                    val polish by AppLanguage.polish.collectAsState()
                    UpdateHost(remember(polish) { UpdateTexts(polish) })
                }
            }
        }
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
