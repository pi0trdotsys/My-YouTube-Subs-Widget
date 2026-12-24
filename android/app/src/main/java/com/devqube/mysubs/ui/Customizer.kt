package com.devqube.mysubs.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devqube.mysubs.data.WIDGET_PRESETS
import com.devqube.mysubs.data.WidgetBackground
import com.devqube.mysubs.data.WidgetConfig
import com.devqube.mysubs.data.WidgetLayout
import com.devqube.mysubs.data.WidgetPreset
import com.devqube.mysubs.data.tr

@Composable
fun Customizer(
    config: WidgetConfig,
    onChange: (WidgetConfig) -> Unit,
    onApplyPreset: (WidgetPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(tr("Gotowe style", "Presets")) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(tr("Własny styl", "Custom")) })
        }

        if (tab == 0) {
            PresetGrid(selectedId = config.usePreset, onApplyPreset = onApplyPreset)
        } else {
            CustomControls(config, onChange)
        }
    }
}

@Composable
private fun PresetGrid(selectedId: String, onApplyPreset: (WidgetPreset) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        WIDGET_PRESETS.chunked(2).forEach { rowPresets ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                rowPresets.forEach { preset ->
                    val selected = selectedId == preset.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { onApplyPreset(preset) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(preset.config.bgComposeColor),
                        )
                        Text(preset.name, fontWeight = FontWeight.Medium)
                    }
                }
                if (rowPresets.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CustomControls(config: WidgetConfig, onChange: (WidgetConfig) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // Układ
        SectionLabel(tr("Układ", "Layout"))
        ChoiceRow(
            options = listOf(
                WidgetLayout.HORIZONTAL to tr("Poziomy", "Horizontal"),
                WidgetLayout.VERTICAL to tr("Pionowy", "Vertical"),
                WidgetLayout.COMPACT to tr("Kompakt", "Compact"),
            ),
            selected = config.layout,
            onSelect = { onChange(config.copy(layout = it)) },
        )

        // Tło
        SectionLabel(tr("Tło", "Background"))
        ChoiceRow(
            options = listOf(
                WidgetBackground.SOLID to tr("Jednolite", "Solid"),
                WidgetBackground.GRADIENT to "Gradient",
                WidgetBackground.GLASS to "Glass",
            ),
            selected = config.background,
            onSelect = { onChange(config.copy(background = it)) },
        )

        // Kolory
        SectionLabel(tr("Kolory", "Colors"))
        ColorField(tr("Tło", "Background"), config.bgColor) { onChange(config.copy(bgColor = it)) }
        ColorField(tr("Tekst", "Text"), config.textColor) { onChange(config.copy(textColor = it)) }
        ColorField(tr("Akcent", "Accent"), config.accentColor) { onChange(config.copy(accentColor = it)) }

        // Opcje
        SectionLabel(tr("Opcje", "Options"))
        ToggleRow(tr("Pokaż etykietę „subskrybentów”", "Show the “subscribers” label"), config.showLabel) {
            onChange(config.copy(showLabel = it))
        }
        ToggleRow(tr("Większa liczba", "Larger number"), config.largeNumber) {
            onChange(config.copy(largeNumber = it))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
}

@Composable
internal fun <T> ChoiceRow(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(10.dp),
                    )
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                        else Color.Transparent,
                    )
                    .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(value) }
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    fontWeight = FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ColorField(label: String, value: String, onChange: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(runCatching { Color(android.graphics.Color.parseColor(value)) }.getOrDefault(Color.Gray))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
        )
        OutlinedTextField(
            value = value,
            onValueChange = { onChange(it) },
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
