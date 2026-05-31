package com.example.emat_dailytask.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.emat_dailytask.data.repository.TaskRepository
import com.example.emat_dailytask.ui.screen.checkin.CheckInScreen
import com.example.emat_dailytask.ui.screen.checkin.CheckInViewModel
import com.example.emat_dailytask.ui.screen.checkin.CheckInViewModelFactory
import com.example.emat_dailytask.ui.screen.history.HistoryScreen
import com.example.emat_dailytask.ui.screen.history.HistoryViewModel
import com.example.emat_dailytask.ui.screen.history.HistoryViewModelFactory
import com.example.emat_dailytask.ui.screen.settings.SettingsScreen
import com.example.emat_dailytask.ui.screen.settings.SettingsViewModel
import com.example.emat_dailytask.ui.screen.settings.SettingsViewModelFactory

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object CheckIn : BottomNavItem("checkin", "打卡", Icons.Default.CheckCircle)
    object History : BottomNavItem("history", "记录", Icons.Default.List)
    object Settings : BottomNavItem("settings", "设置", Icons.Default.Settings)
}

@Composable
fun AppNavigation(
    taskRepository: TaskRepository,
    application: android.app.Application
) {
    val navController = rememberNavController()
    val navItems = listOf(BottomNavItem.CheckIn, BottomNavItem.History, BottomNavItem.Settings)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                navItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.CheckIn.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.CheckIn.route) {
                val viewModel: CheckInViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = CheckInViewModelFactory(application, taskRepository)
                )
                CheckInScreen(viewModel = viewModel)
            }

            composable(BottomNavItem.History.route) {
                val viewModel: HistoryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = HistoryViewModelFactory(taskRepository)
                )
                HistoryScreen(viewModel = viewModel)
            }

            composable(BottomNavItem.Settings.route) {
                val viewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = SettingsViewModelFactory(application)
                )
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
