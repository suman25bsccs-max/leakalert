package com.leakalert.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.leakalert.app.ui.screens.AlertsScreen
import com.leakalert.app.ui.screens.BlueprintScreen
import com.leakalert.app.ui.screens.HomeScreen
import com.leakalert.app.ui.screens.SensorsScreen
import com.leakalert.app.ui.screens.SettingsScreen
import com.leakalert.app.ui.theme.LeakAlertTheme
import com.leakalert.app.ui.theme.StatusRed
import com.leakalert.app.viewmodel.LeakAlertViewModel

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

private val navTabs = listOf(
    NavTab("Home", Icons.Filled.Home),
    NavTab("Blueprint", Icons.Filled.Map),
    NavTab("Sensors", Icons.Filled.Sensors),
    NavTab("Alerts", Icons.Filled.Notifications),
    NavTab("Settings", Icons.Filled.Settings)
)

@Composable
fun LeakAlertApp(viewModel: LeakAlertViewModel) {
    val state by viewModel.state.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LeakAlertTheme(darkTheme = state.settings.darkModeEnabled) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    navTabs.forEachIndexed { index, tab ->
                        val showBadge = index == 3 && state.unresolvedAlertCount > 0
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = {
                                if (showBadge) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = StatusRed) {
                                                Text(state.unresolvedAlertCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        state = state,
                        onToggleValve = viewModel::toggleValve,
                        onSimulateRandomLeak = viewModel::simulateRandomLeak,
                        onSimulateRoomLeak = viewModel::simulateRoomLeak,
                        onResolveAllLeaks = viewModel::resolveAllLeaks,
                        onSendTestNotification = viewModel::sendTestNotification,
                        onNavigateToTab = { selectedTab = it }
                    )
                    1 -> BlueprintScreen(
                        state = state,
                        onToggleValve = viewModel::toggleValve,
                        onSimulateLeak = viewModel::simulateLeakOnSensor,
                        onResolveLeak = viewModel::resolveSensorLeak,
                        onToggleSensorActive = viewModel::toggleSensorActive
                    )
                    2 -> SensorsScreen(
                        state = state,
                        onToggleSensorActive = viewModel::toggleSensorActive,
                        onSimulateLeak = viewModel::simulateLeakOnSensor,
                        onResolveLeak = viewModel::resolveSensorLeak
                    )
                    3 -> AlertsScreen(
                        state = state,
                        onResolveEvent = viewModel::resolveEvent,
                        onResolveAllLeaks = viewModel::resolveAllLeaks,
                        onClearResolvedHistory = viewModel::clearResolvedHistory,
                        onSimulateRandomLeak = viewModel::simulateRandomLeak
                    )
                    4 -> SettingsScreen(
                        state = state,
                        onUpdateSettings = viewModel::updateSettings,
                        onToggleValve = viewModel::toggleValve,
                        onSendTestNotification = viewModel::sendTestNotification,
                        onSimulateRandomLeak = viewModel::simulateRandomLeak,
                        onResolveAllLeaks = viewModel::resolveAllLeaks,
                        onResetDemoData = viewModel::resetDemoData
                    )
                }
            }
        }
    }
}
