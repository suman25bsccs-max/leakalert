package com.leakalert.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leakalert.app.data.AppSettings
import com.leakalert.app.data.LeakAlertState
import com.leakalert.app.ui.components.CleanCard
import com.leakalert.app.ui.components.SectionHeader
import com.leakalert.app.ui.theme.StatusAmber
import com.leakalert.app.ui.theme.StatusRed
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: LeakAlertState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onToggleValve: () -> Unit,
    onSendTestNotification: () -> Unit,
    onSimulateRandomLeak: () -> Unit,
    onResolveAllLeaks: () -> Unit,
    onResetDemoData: () -> Unit
) {
    val settings = state.settings

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings & Test Lab",
                subtitle = "Preferences are saved locally across app restarts"
            )
        }

        // Appearance (Dark Mode / Light Mode)
        item {
            CleanCard {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                SettingSwitchRow(
                    title = "Dark Mode",
                    subtitle = if (settings.darkModeEnabled) "Dark theme active across all screens" else "Light blue-and-white theme active",
                    checked = settings.darkModeEnabled,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(darkModeEnabled = checked) }
                    }
                )
            }
        }

        // Protection & Notification Settings
        item {
            CleanCard {
                Text(
                    text = "Protection & Alerts",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                SettingSwitchRow(
                    title = "Instant Leak Notifications",
                    subtitle = "Show Android push notifications on leak",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(notificationsEnabled = checked) }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                SettingSwitchRow(
                    title = "Auto-Shutoff Smart Valve",
                    subtitle = "Automatically close main water valve on leak",
                    checked = settings.autoShutoffOnLeak,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(autoShutoffOnLeak = checked) }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                SettingSwitchRow(
                    title = "Live Sensor Simulation",
                    subtitle = "Continuously update simulated moisture & flow",
                    checked = settings.liveSimulationEnabled,
                    onCheckedChange = { checked ->
                        onUpdateSettings { it.copy(liveSimulationEnabled = checked) }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Moisture Alert Threshold: ${settings.moistureThresholdPercent}%",
                    style = MaterialTheme.typography.bodyLarge
                )
                Slider(
                    value = settings.moistureThresholdPercent.toFloat(),
                    onValueChange = { value ->
                        onUpdateSettings { it.copy(moistureThresholdPercent = value.roundToInt()) }
                    },
                    valueRange = 25f..75f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        // Test & Simulation Controls
        item {
            CleanCard {
                Text(
                    text = "Feature Testing Controls",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onSimulateRandomLeak,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text("Simulate Water Leak")
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendTestNotification,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Test Notification")
                    }
                    OutlinedButton(
                        onClick = onToggleValve,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (state.valveOpen) "Shut Valve" else "Open Valve")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onResolveAllLeaks,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Resolve Leaks")
                    }
                    OutlinedButton(
                        onClick = onResetDemoData,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Reset Data", color = StatusAmber)
                    }
                }
            }
        }

        // Honest Simulation Disclosure
        item {
            CleanCard {
                Text(
                    text = "About LeakAlert Simulation",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "LeakAlert v1.1.0 uses simulated sensor telemetry and a simulated smart valve controller to demonstrate leak detection, 3-floor + rooftop blueprint mapping, instant notifications, and local persistence. No physical hardware sensors or motorized valves are connected.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
