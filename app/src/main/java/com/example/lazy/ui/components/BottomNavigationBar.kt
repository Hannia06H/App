package com.example.lazy.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.lazy.ui.navigation.Screen

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        Screen.Home,
        Screen.Notifications,
        Screen.Settings,
        Screen.Profile
    )

    NavigationBar {
        items.forEach { screen ->
            NavigationBarItem(
                icon = {
                    when (screen) {
                        Screen.Home -> Icon(Icons.Default.Home, "Home")
                        Screen.Notifications -> Icon(Icons.Default.Notifications, "Notifications")
                        Screen.Settings -> Icon(Icons.Default.Settings, "Settings")
                        Screen.Profile -> Icon(Icons.Default.Person, "Profile")
                        else -> Icon(Icons.Default.Help, "Unknown")
                    }
                },
                label = { Text(screen.route.capitalize()) },
                selected = currentRoute(navController) == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@Composable
private fun currentRoute(navController: NavController): String? {
    return navController.currentDestination?.route
}