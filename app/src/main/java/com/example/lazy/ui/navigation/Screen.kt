package com.example.lazy.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val icon: ImageVector) {

        object Home : Screen("home", Icons.Default.Home)
        object Notifications : Screen("notifications", Icons.Default.Notifications)
        object Settings : Screen("settings", Icons.Default.Settings)
        object Profile : Screen("profile", Icons.Default.Person)
    }


