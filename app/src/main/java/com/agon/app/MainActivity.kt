package com.agon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.agon.app.ui.screens.AlertsScreen
import com.agon.app.ui.screens.DashboardScreen
import com.agon.app.ui.screens.DriversScreen
import com.agon.app.ui.screens.FleetScreen
import com.agon.app.ui.screens.LiveTrackingScreen
import com.agon.app.ui.screens.SettingsScreen
import com.agon.app.ui.theme.AgonAppTheme
import com.agon.app.viewmodel.FleetViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AgonAppTheme(darkTheme = true) { // Force dark theme for Command Center look
                MainApp()
            }
        }
    }
}

private data class NavDestination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val destinations = listOf(
    NavDestination("tracking", "Live", Icons.Default.Map),
    NavDestination("fleet", "Fleet", Icons.Default.DirectionsCar),
    NavDestination("alerts", "Alerts", Icons.Default.Warning),
    NavDestination("drivers", "Drivers", Icons.Default.Groups),
    NavDestination("analytics", "Stats", Icons.Default.QueryStats),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    val navController = rememberNavController()
    val fleetViewModel: FleetViewModel = viewModel()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val unacknowledged by fleetViewModel.unacknowledgedCount.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { BrandTitle(currentRoute) },
                actions = {
                    IconButton(onClick = {
                        navController.navigate("alerts") { launchSingleTop = true }
                    }) {
                        BadgedBox(badge = {
                            if (unacknowledged > 0) {
                                Badge(containerColor = MaterialTheme.colorScheme.error) {
                                    Text(unacknowledged.toString())
                                }
                            }
                        }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                        }
                    }
                    IconButton(onClick = {
                        navController.navigate("settings") { launchSingleTop = true }
                    }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = { BottomNav(navController, currentRoute) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "tracking", // Prioritize Live Tracking
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("tracking") { LiveTrackingScreen(fleetViewModel) }
            composable("fleet") { FleetScreen(fleetViewModel) }
            composable("alerts") { AlertsScreen(fleetViewModel) }
            composable("drivers") { DriversScreen(fleetViewModel) }
            composable("analytics") { DashboardScreen(fleetViewModel) }
            composable("settings") { SettingsScreen() }
        }
    }
}

@Composable
private fun BrandTitle(currentRoute: String?) {
    val subtitle = when (currentRoute) {
        "tracking" -> "LIVE TRACKING"
        "fleet" -> "FLEET MANAGEMENT"
        "alerts" -> "ALERTS & INCIDENTS"
        "drivers" -> "DRIVER ROSTER"
        "analytics" -> "ANALYTICS"
        "settings" -> "ADMIN SETTINGS"
        else -> "COMMAND CENTER"
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text("SK", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        androidx.compose.foundation.layout.Column {
            Text("S KHAN ROADWAYS", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BottomNav(navController: NavHostController, currentRoute: String?) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        destinations.forEach { dest ->
            NavigationBarItem(
                icon = { Icon(dest.icon, contentDescription = dest.label) },
                label = { Text(dest.label) },
                selected = currentRoute == dest.route,
                onClick = {
                    navController.navigate(dest.route) {
                        popUpTo("tracking") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                )
            )
        }
    }
}
