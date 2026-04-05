package com.devid_cda.feedarticlecomposeversion.screens

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Main : Screen("main")
    object Create : Screen("create")
    object Edit : Screen("edit/{articleId}") {
        fun articleRoute(articleId: Long) = "edit/$articleId"

    }
}