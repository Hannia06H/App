package com.example.lazy.ui.screens.home

import com.example.lazy.viewmodel.ArticleViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

import com.example.lazy.ScrollAnimatedCards
import com.example.lazy.ui.components.BottomNavigationBar


@Composable
fun HomeScreen(viewModel: ArticleViewModel = viewModel(), navController: NavHostController)
 {
    val articles by viewModel.articles.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else {
            if (articles.isEmpty()) {
                Text(
                    text = "No hay artículos disponibles",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                ScrollAnimatedCards(
                    articles = articles,
                    navController = navController,
                    viewModel = viewModel
                )

            }
        }
    }
}



