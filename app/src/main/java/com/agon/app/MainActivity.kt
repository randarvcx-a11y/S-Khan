package com.agon.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.agon.app.data.Repository
import com.agon.app.ui.screens.BookServiceScreen
import com.agon.app.ui.screens.DashboardScreen
import com.agon.app.ui.screens.DispatchScreen
import com.agon.app.ui.screens.LedgerScreen
import com.agon.app.ui.screens.PartsScreen
import com.agon.app.ui.theme.AgonAppTheme
import com.agon.app.viewmodel.CommandViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AgonAppTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val vm: CommandViewModel = viewModel()
    val navController = rememberNavController()
    val snackState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(vm) {
        vm.events.collect { message ->
            snackState.showSnackbar(message)
        }
    }

    val callHelpline: () -> Unit = {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse(Repository.HELPLINE_TEL)))
        } catch (e: Exception) {
            vm.notify("No dialer app found on this device")
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = callHelpline,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Filled.PhoneInTalk, contentDescription = "Call helpline") },
                text = {
                    Text(
                        "24/7 HELPLINE",
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                    )
                },
            )
        },
        bottomBar = { SkBottomBar(navController) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("dashboard") {
                DashboardScreen(
                    vm = vm,
                    onEmergency = {
                        navController.navigate("book?urgent=true") {
                            popUpTo("dashboard")
                            launchSingleTop = true
                        }
                    },
                    onTrack = { navController.navTo("dispatch") },
                    onCall = callHelpline,
                )
            }
            composable("dispatch") { DispatchScreen(vm) }
            composable(
                route = "book",
                arguments = listOf(navArgument("urgent") { type = NavType.BoolType; defaultValue = false }),
            ) { backStack ->
                BookServiceScreen(
                    vm = vm,
                    urgent = backStack.arguments?.getBoolean("urgent") ?: false,
                    onTrack = { navController.navTo("dispatch") },
                )
            }
            composable("parts") { PartsScreen(vm) }
            composable("ledger") { LedgerScreen(vm) }
        }
    }
}

private fun NavHostController.navTo(route: String) {
    navigate(route) {
        popUpTo("dashboard")
        launchSingleTop = true
    }
}

@Composable
private fun SkBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        NavItem(currentRoute, "dashboard", "Command", Icons.Outlined.SpaceDashboard, Icons.Filled.SpaceDashboard, navController)
        NavItem(currentRoute, "dispatch", "Dispatch", Icons.Outlined.LocalShipping, Icons.Filled.LocalShipping, navController)
        NavigationBarItem(
            selected = currentRoute == "book",
            onClick = { navController.navigate("book") { popUpTo("dashboard"); launchSingleTop = true } },
            icon = {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.BuildCircle,
                        contentDescription = "Book service",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            },
            label = { Text("Book", fontWeight = FontWeight.Bold) },
        )
        NavItem(currentRoute, "parts", "Parts", Icons.Outlined.PrecisionManufacturing, Icons.Filled.PrecisionManufacturing, navController)
        NavItem(currentRoute, "ledger", "Ledger", Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong, navController)
    }
}

@Composable
private fun RowScope.NavItem(
    currentRoute: String?,
    route: String,
    label: String,
    outlinedIcon: ImageVector,
    filledIcon: ImageVector,
    navController: NavHostController,
) {
    val selected = currentRoute == route
    NavigationBarItem(
        selected = selected,
        onClick = { navController.navTo(route) },
        icon = {
            Icon(
                if (selected) filledIcon else outlinedIcon,
                contentDescription = label,
            )
        },
        label = { Text(label) },
    )
}
