package com.devqube.mysubs

import android.Manifest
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
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devqube.mysubs.notify.Notifications
import com.devqube.mysubs.ui.MainScreen
import com.devqube.mysubs.ui.MainViewModel
import com.devqube.mysubs.ui.theme.MyYouTubeSubsTheme
import com.devqube.mysubs.work.WorkScheduler

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* wynik nieistotny */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Notifications.ensureChannel(this)
        WorkScheduler.ensureScheduled(this)
        maybeRequestNotificationPermission()

        setContent {
            MyYouTubeSubsTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val vm: MainViewModel = viewModel()
                    val config by vm.config.collectAsState()
                    MainScreen(
                        config = config,
                        onChange = vm::update,
                        onApplyPreset = vm::applyPreset,
                        onSaveChannel = vm::saveChannel,
                        onRefreshNow = vm::refreshNow,
                    )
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
