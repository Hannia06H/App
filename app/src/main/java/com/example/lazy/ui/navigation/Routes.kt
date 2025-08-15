package com.example.lazy.ui.navigation

// Ubicación: navigation/Routes.kt
object Routes {
    // Pantallas principales
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CREATE_ARTICLE = "create_article"
    const val EDIT_ARTICLE = "edit_article/{id}"  // Recibe parámetro ID

    // Rutas con parámetros (helpers)
    fun editArticle(id: Int): String = "edit_article/$id"
}