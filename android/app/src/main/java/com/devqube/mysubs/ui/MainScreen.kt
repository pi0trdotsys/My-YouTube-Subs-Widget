package com.devqube.mysubs.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.WidgetPreset
import com.devqube.mysubs.update.UpdateCard
import com.devqube.mysubs.update.UpdateTexts
import com.devqube.mysubs.widget.SubsWidgetReceiver
import com.devqube.mysubs.widget.formatCount

@Composable
fun MainScreen(
    config: WidgetConfig,
    onChange: (WidgetConfig) -> Unit,
    onApplyPreset: (WidgetPreset) -> Unit,
    onSaveChannel: (channelId: String, apiKey: String, notify: Boolean) -> Unit,
    onRefreshNow: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Nagłówek
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                "YouTube Subscriber Widget",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                "Widget 2×1 na ekran główny. Skaluje się do 2×1 i powiadamia o nowych subskrybentach.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
            )
        }

        PhoneMockup(config, modifier = Modifier.align(Alignment.CenterHorizontally))

        // Dodanie widgetu do ekranu głównego
        AddWidgetButton()

        // Customizacja
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Customizacja", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Customizer(config = config, onChange = onChange, onApplyPreset = onApplyPreset)
            }
        }

        // Dane kanału
        ChannelSettings(config = config, onSaveChannel = onSaveChannel, onRefreshNow = onRefreshNow)

        // Aktualizacje aplikacji
        Card(modifier = Modifier.fillMaxWidth()) {
            UpdateCard(Modifier.padding(20.dp), remember { UpdateTexts(true) })
        }

        StudioBadge()
    }
}

@Composable
private fun AddWidgetButton() {
    val context = LocalContext.current
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return

    Button(
        onClick = {
            manager.requestPinAppWidget(
                ComponentName(context, SubsWidgetReceiver::class.java),
                null,
                null,
            )
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Dodaj widget do ekranu głównego")
    }
}

@Composable
private fun ChannelSettings(
    config: WidgetConfig,
    onSaveChannel: (String, String, Boolean) -> Unit,
    onRefreshNow: () -> Unit,
) {
    var channelId by remember { mutableStateOf(config.channelId) }
    var apiKey by remember { mutableStateOf(config.apiKey) }
    var notify by remember { mutableStateOf(config.notifyOnNewSub) }

    // Zsynchronizuj lokalny stan, gdy dane zostaną wczytane z DataStore.
    LaunchedEffect(config.channelId, config.apiKey, config.notifyOnNewSub) {
        channelId = config.channelId
        apiKey = config.apiKey
        notify = config.notifyOnNewSub
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Dane kanału", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "Podaj ID kanału YouTube oraz klucz API (YouTube Data API v3). Aplikacja co ~15 min sprawdza liczbę subskrybentów.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )

            if (config.hasChannel) {
                Text(
                    buildString {
                        append(config.channelTitle.ifBlank { "Kanał" })
                        append(" — ")
                        append(formatCount(config.count))
                        append(" subskrybentów")
                    },
                    fontWeight = FontWeight.Medium,
                )
            }

            OutlinedTextField(
                value = channelId,
                onValueChange = { channelId = it },
                label = { Text("ID kanału (np. UC_x5XG1OV2P6uZZ5FSM9Ttw)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("Klucz API") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Powiadamiaj o nowych subskrybentach", modifier = Modifier.weight(1f))
                Switch(checked = notify, onCheckedChange = { notify = it })
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onSaveChannel(channelId, apiKey, notify) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Zapisz i odśwież")
                }
                OutlinedButton(
                    onClick = onRefreshNow,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Odśwież teraz")
                }
            }
        }
    }
}
