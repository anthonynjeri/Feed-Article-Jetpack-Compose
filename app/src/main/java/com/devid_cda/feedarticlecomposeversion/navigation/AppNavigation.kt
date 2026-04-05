package com.devid_cda.feedarticlecomposeversion.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.devid_cda.feedarticlecomposeversion.features.create.CreateArticleScreen
import com.devid_cda.feedarticlecomposeversion.features.create.CreateViewModel
import com.devid_cda.feedarticlecomposeversion.features.edit.EditArticleScreen
import com.devid_cda.feedarticlecomposeversion.features.edit.EditArticleViewModel
import com.devid_cda.feedarticlecomposeversion.features.login.LoginScreen
import com.devid_cda.feedarticlecomposeversion.features.login.LoginViewModel
import com.devid_cda.feedarticlecomposeversion.features.main.MainScreen
import com.devid_cda.feedarticlecomposeversion.features.main.MainViewModel
import com.devid_cda.feedarticlecomposeversion.features.register.RegisterScreen
import com.devid_cda.feedarticlecomposeversion.features.register.RegisterViewModel
import com.devid_cda.feedarticlecomposeversion.features.splash.SplashScreen
import com.devid_cda.feedarticlecomposeversion.features.splash.SplashViewModel
import com.devid_cda.feedarticlecomposeversion.screens.Screen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = Screen.Splash.route) {
        composable(
            Screen.Splash.route,
            popEnterTransition = { slideInHorizontally { it } },
            popExitTransition = { slideOutHorizontally { it } },
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            val splashViewModel: SplashViewModel = hiltViewModel()
            SplashScreen(navController, splashViewModel)
        }
        composable(
            Screen.Login.route,
            popEnterTransition = { slideInHorizontally { it } },
            popExitTransition = { slideOutHorizontally { it } },
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            val loginViewModel: LoginViewModel = hiltViewModel()
            LoginScreen(navController, loginViewModel)
        }
        composable(
            Screen.Register.route,
            popEnterTransition = { slideInHorizontally { it } },
            popExitTransition = { slideOutHorizontally { it } },
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            val registerViewModel: RegisterViewModel = hiltViewModel()
            RegisterScreen(navController, registerViewModel)
        }
        composable(
            Screen.Main.route,
            popEnterTransition = { slideInHorizontally { it } },
            popExitTransition = { slideOutHorizontally { it } },
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            val mainViewModel: MainViewModel = hiltViewModel()
            MainScreen(navController, mainViewModel)
        }
        composable(
            Screen.Create.route,
            popEnterTransition = { slideInHorizontally { it } },
            popExitTransition = { slideOutHorizontally { it } },
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            val createViewModel: CreateViewModel = hiltViewModel()
            CreateArticleScreen(navController, createViewModel)
        }
        composable(
            Screen.Edit.route,
            arguments = listOf(
                navArgument(name = "articleId") { type = NavType.LongType }
            ),
            popEnterTransition = { slideInHorizontally { it } },
            popExitTransition = { slideOutHorizontally { it } },
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            val editViewModel: EditArticleViewModel = hiltViewModel()
            EditArticleScreen(navController, editViewModel)
        }

    }
}