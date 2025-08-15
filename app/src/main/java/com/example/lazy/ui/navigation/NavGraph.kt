package com.example.lazy.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lazy.ui.screens.auth.LoginScreen
import com.example.lazy.ui.screens.auth.RegisterScreen
import com.example.lazy.ui.screens.create.CreateArticleScreen
import com.example.lazy.ui.screens.edit.EditArticleScreen
import com.example.lazy.ui.screens.home.HomeScreen
import com.example.lazy.ui.screens.notifications.NotificationsScreen
import com.example.lazy.ui.screens.profile.ProfileScreen
import com.example.lazy.ui.screens.settings.SettingsScreen
import com.example.lazy.viewmodel.ArticleViewModel
import com.example.lazy.viewmodel.AuthViewModel

// Ubicación: navigation/NavGraph.kt
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel,
    articleViewModel: ArticleViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME  // Cambia a LOGIN si lo prefieres
    ) {
        // Pantalla Home (ya existente)
        composable(Routes.HOME) {
            HomeScreen(
                navController = navController,  // ← Mantén tu lógica actual
                viewModel = articleViewModel
            )
        }

        // Pantalla Crear Artículo
        composable(Routes.CREATE_ARTICLE) {
            CreateArticleScreen(
                navController = navController,  // ← Sin cambios
                viewModel = articleViewModel
            )
        }

        // Pantalla Editar (con parámetro ID)
        composable(
            route = Routes.EDIT_ARTICLE,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getInt("id") ?: 0
            EditArticleScreen(
                navController = navController,
                viewModel = articleViewModel,
                articleId = articleId
            )
        }
    }
}