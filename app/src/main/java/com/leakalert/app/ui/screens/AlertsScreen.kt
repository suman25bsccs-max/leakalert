package com.leakalert.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.leakalert.app.data.LeakAlertState
import com.leakalert.app.ui.components.CleanCard
import com.leakalert.app.ui.components.SectionHeader
import com.leakalert.app.ui.components.StatusPill
import com.leakalert.app.ui.components.formatTimestamp
import com.leakalert.app.ui.theme.LocalIsDarkTheme
import com.leakalert.app.ui.theme.StatusGreen
import com.leakalert.app.ui.theme.StatusGreenBg
import com.leakalert.app.ui.theme.StatusGreenBgDark
import com.leakalert.app.ui.theme.StatusRed
import com.leakalert.app.ui.theme.StatusRedBg
import com.leakalert.app.ui.theme.StatusRedBgDark

private enum class AlertFilter { ALL, ACTIVE, RESOLVED }

@Composable
fun AlertsScreen(
    state: LeakAlertState,
    onResolveEvent: (String) -> Unit,
    onResolveAllLeaks: () -> Unit,
    onClearResolvedHistory: () -> Unit,
    onSimulateRandomLeak: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    var filter by remember { mutableStateOf(AlertFilter.ALL) }

    val filteredEvents = remember(state.leakHistory, filter) {
        when (filter) {
            AlertFilter.ALL -> state.leakHistory
            AlertFilter.ACTIVE -> state.leakHistory.filter { !it.resolved }
            AlertFilter.RESOLVED -> state.leakHistory.filter { it.resolved }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Alerts & Leak History",
                subtitle = "${state.unresolvedAlertCount} Active • ${state.leakHistory.size} Total Events",
                trailing = {
                    if (state.leakHistory.any { it.resolved }) {
                        TextButton(onClick = onClearResolvedHistory) {
                            Text("Clear Resolved", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        }

        if (state.unresolvedAlertCount > 0) {
            item {
                CleanCard(
                    containerColor = if (isDark) StatusRedBgDark else StatusRedBg,
                    borderColor = StatusRed
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.unresolvedAlertCount} Active Leak Alert(s)",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isDark) Color(0xFFFCA5A5) else StatusRed
                            )
                            Text(
                                text = "Immediate inspection recommended.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onResolveAllLeaks,
                            colors = ButtonDefaults.buttonColors(containerColor = StatusRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Resolve All")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == AlertFilter.ALL,
                    onClick = { filter = AlertFilter.ALL },
                    label = { Text("All (${state.leakHistory.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = filter == AlertFilter.ACTIVE,
                    onClick = { filter = AlertFilter.ACTIVE },
                    label = { Text("Active (${state.unresolvedAlertCount})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                FilterChip(
                    selected = filter == AlertFilter.RESOLVED,
                    onClick = { filter = AlertFilter.RESOLVED },
                    label = { Text("Resolved (${state.leakHistory.count { it.resolved }})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        if (filteredEvents.isEmpty()) {
            item {
                CleanCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No leak events in this view.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Use the button below to test leak detection and history logging.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onSimulateRandomLeak,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Simulate Leak Event", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        } else {
            items(filteredEvents, key = { it.id }) { event ->
                CleanCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = event.roomName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = event.sensorName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = if (event.resolved) "Resolved" else event.severity,
                            textColor = if (event.resolved) StatusGreen else {
                                if (isDark) Color(0xFFFCA5A5) else StatusRed
                            },
                            backgroundColor = if (event.resolved) {
                                if (isDark) StatusGreenBgDark else StatusGreenBg
                            } else {
                                if (isDark) StatusRedBgDark else StatusRedBg
                            },
                            dotColor = if (event.resolved) StatusGreen else StatusRed
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Detected: ${formatTimestamp(event.timestampMillis)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Peak Moisture: ${event.moisturePercent}% • Auto-Shutoff: ${if (event.valveAutoClosed) "Yes" else "No"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (event.resolved && event.resolvedMillis != null) {
                        Text(
                            text = "Resolved: ${formatTimestamp(event.resolvedMillis)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusGreen
                        )
                    }

                    if (!event.resolved) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onResolveEvent(event.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Mark as Resolved")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
