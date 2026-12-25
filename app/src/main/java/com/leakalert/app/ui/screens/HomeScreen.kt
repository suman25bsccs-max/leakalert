package com.leakalert.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leakalert.app.data.LeakAlertState
import com.leakalert.app.ui.components.CleanCard
import com.leakalert.app.ui.components.SectionHeader
import com.leakalert.app.ui.components.StatusPill
import com.leakalert.app.ui.components.formatTimestamp
import com.leakalert.app.ui.theme.LocalIsDarkTheme
import com.leakalert.app.ui.theme.PrimaryBlue
import com.leakalert.app.ui.theme.PrimaryBlueDark
import com.leakalert.app.ui.theme.StatusAmber
import com.leakalert.app.ui.theme.StatusAmberBg
import com.leakalert.app.ui.theme.StatusAmberBgDark
import com.leakalert.app.ui.theme.StatusGreen
import com.leakalert.app.ui.theme.StatusGreenBg
import com.leakalert.app.ui.theme.StatusGreenBgDark
import com.leakalert.app.ui.theme.StatusRed
import com.leakalert.app.ui.theme.StatusRedBg
import com.leakalert.app.ui.theme.StatusRedBgDark
import com.leakalert.app.ui.theme.SurfaceWhite

@Composable
fun HomeScreen(
    state: LeakAlertState,
    onToggleValve: () -> Unit,
    onSimulateRandomLeak: () -> Unit,
    onSimulateRoomLeak: (String) -> Unit,
    onResolveAllLeaks: () -> Unit,
    onSendTestNotification: () -> Unit,
    onNavigateToTab: (Int) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val activeLeaks = state.activeLeaks
    val hasLeak = activeLeaks.isNotEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "LeakAlert",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Smart Water Leak Detection",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusPill(
                    text = if (state.settings.liveSimulationEnabled) "Live Sim" else "Paused",
                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                    dotColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        // System Status Hero Card
        item {
            if (hasLeak) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isDark) StatusRedBgDark else StatusRedBg,
                    border = BorderStroke(1.5.dp, StatusRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = StatusRed,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "WATER LEAK DETECTED!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isDark) Color(0xFFFCA5A5) else StatusRed,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Affected: ${activeLeaks.joinToString { "${it.roomName} (${it.moisturePercent}%)" }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onResolveAllLeaks,
                                colors = ButtonDefaults.buttonColors(containerColor = StatusRed),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Resolve Leak")
                            }
                            OutlinedButton(
                                onClick = { onNavigateToTab(1) },
                                border = BorderStroke(1.dp, StatusRed),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (isDark) Color(0xFFFCA5A5) else StatusRed
                                ),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Blueprint")
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PrimaryBlue, PrimaryBlueDark)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Home Protected",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SurfaceWhite
                                    )
                                    Text(
                                        text = "No water leaks detected across ${state.sensors.size} sensors",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigateToTab(1) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Filled.Map, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("View Blueprint", color = SurfaceWhite, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigateToTab(2) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Filled.Sensors, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Monitor Sensors", color = SurfaceWhite, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Smart Valve Control Card
        item {
            CleanCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.valveOpen) MaterialTheme.colorScheme.primaryContainer
                                    else if (isDark) StatusAmberBgDark else StatusAmberBg
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PowerSettingsNew,
                                contentDescription = null,
                                tint = if (state.valveOpen) MaterialTheme.colorScheme.primary else StatusAmber
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Smart Main Water Valve",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (state.valveOpen) "Water Supply: ON (Flowing)" else "Water Supply: OFF (Shut)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (state.valveOpen) StatusGreen else StatusAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Switch(
                        checked = state.valveOpen,
                        onCheckedChange = { onToggleValve() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SurfaceWhite,
                            checkedTrackColor = PrimaryBlue,
                            uncheckedThumbColor = SurfaceWhite,
                            uncheckedTrackColor = StatusAmber
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onToggleValve,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.valveOpen) StatusAmber else PrimaryBlue
                    )
                ) {
                    Text(
                        text = if (state.valveOpen) "Emergency Shut Off Water Supply" else "Turn Water Supply Back ON",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Quick Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    title = "Active",
                    value = "${state.activeSensorCount}/${state.sensors.size}",
                    accent = StatusGreen,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(2) }
                )
                MetricTile(
                    title = "Leaks",
                    value = "${state.activeLeaks.size}",
                    accent = if (hasLeak) StatusRed else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(3) }
                )
                MetricTile(
                    title = "History",
                    value = "${state.leakHistory.size}",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(3) }
                )
            }
        }

        // Simulation & Test Controls
        item {
            CleanCard {
                SectionHeader(
                    title = "Test & Simulation Lab",
                    subtitle = "Trigger simulated water leaks & verify alerts"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSimulateRandomLeak,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Simulate Leak", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSendTestNotification,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test Alert", maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSimulateRoomLeak("basement_storage") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text("Basement", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onSimulateRoomLeak("kitchen_f2") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text("Kitchen", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onSimulateRoomLeak("main_bath") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text("Bath", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onSimulateRoomLeak("rooftop_tank") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text("Rooftop", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }

        // Recent Leak History Preview
        item {
            SectionHeader(
                title = "Recent Leak History",
                trailing = {
                    TextButton(onClick = { onNavigateToTab(3) }) {
                        Text("See All", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }

        val recent = state.leakHistory.take(2)
        if (recent.isEmpty()) {
            item {
                CleanCard {
                    Text(
                        text = "No leak events recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(recent, key = { it.id }) { event ->
                CleanCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${event.roomName} • ${event.sensorName}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = formatTimestamp(event.timestampMillis),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = if (event.resolved) "Resolved" else "Active",
                            textColor = if (event.resolved) StatusGreen else StatusRed,
                            backgroundColor = if (event.resolved) {
                                if (isDark) StatusGreenBgDark else StatusGreenBg
                            } else {
                                if (isDark) StatusRedBgDark else StatusRedBg
                            }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    CleanCard(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
