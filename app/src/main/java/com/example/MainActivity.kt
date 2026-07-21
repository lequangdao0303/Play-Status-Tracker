package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.ViewModelProvider
import com.example.ui.activity.ActivityLogScreen
import com.example.ui.activity.ActivityLogViewModel
import com.example.ui.add.AddAppScreen
import com.example.ui.add.AddAppViewModel
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.dashboard.DashboardViewModel
import com.example.ui.detail.AppDetailScreen
import com.example.ui.detail.AppDetailViewModel
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Define items for bottom navigation
    val bottomNavItems = listOf(
        BottomNavItem("Dashboard", "dashboard", Icons.Default.Dashboard),
        BottomNavItem("Activity Log", "activity_log", Icons.Default.History),
        BottomNavItem("Settings", "settings", Icons.Default.Settings)
    )

    // Determine if we should show the bottom bar (only on main tabs)
    val showBottomBar = currentDestination?.route in listOf("dashboard", "activity_log", "settings")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF1A1C1E),
        bottomBar = {
            if (showBottomBar) {
                Column {
                    Divider(color = Color(0xFF3C4043), thickness = 1.dp)
                    NavigationBar(
                        containerColor = Color(0xFF202124),
                        tonalElevation = 0.dp
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text(item.label, fontSize = 10.sp, fontWeight = FontWeight.Medium) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFFD6E3FF),
                                    selectedTextColor = Color(0xFFD6E3FF),
                                    unselectedIconColor = Color(0xFF8E919A),
                                    unselectedTextColor = Color(0xFF8E919A),
                                    indicatorColor = Color(0xFF3E4759)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = ViewModelProvider.Factory)
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onAddAppClick = { navController.navigate("add_app") },
                    onAppClick = { pkg -> navController.navigate("app_detail/$pkg") },
                    onSettingsClick = { navController.navigate("settings") }
                )
            }
            
            composable("activity_log") {
                val activityViewModel: ActivityLogViewModel = viewModel(factory = ViewModelProvider.Factory)
                ActivityLogScreen(
                    viewModel = activityViewModel,
                    onAppClick = { pkg -> navController.navigate("app_detail/$pkg") }
                )
            }
            
            composable("settings") {
                val settingsViewModel: SettingsViewModel = viewModel(factory = ViewModelProvider.Factory)
                SettingsScreen(viewModel = settingsViewModel)
            }
            
            composable("add_app") {
                val addAppViewModel: AddAppViewModel = viewModel(factory = ViewModelProvider.Factory)
                AddAppScreen(
                    viewModel = addAppViewModel,
                    onBackClick = { navController.popBackStack() },
                    onAppAdded = {
                        navController.navigate("dashboard") {
                            popUpTo("dashboard") { inclusive = false }
                        }
                    }
                )
            }
            
            composable(
                route = "app_detail/{packageName}",
                arguments = listOf(navArgument("packageName") { type = NavType.StringType })
            ) { backStackEntry ->
                val packageName = backStackEntry.arguments?.getString("packageName") ?: ""
                val detailViewModel: AppDetailViewModel = viewModel(factory = ViewModelProvider.Factory)
                AppDetailScreen(
                    viewModel = detailViewModel,
                    packageName = packageName,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
