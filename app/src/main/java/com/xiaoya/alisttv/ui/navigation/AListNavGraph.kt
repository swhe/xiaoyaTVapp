package com.xiaoya.alisttv.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.xiaoya.alisttv.ui.browse.BrowseScreen
import com.xiaoya.alisttv.ui.home.HomeScreen
import com.xiaoya.alisttv.ui.login.LoginScreen
import com.xiaoya.alisttv.ui.player.PlayerScreen
import com.xiaoya.alisttv.ui.session.SessionViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import java.net.URLDecoder
import java.net.URLEncoder

sealed class AListRoute(val route: String) {
    data object Login : AListRoute("login")
    data object Home : AListRoute("home")
    data object Browse : AListRoute("browse/{path}") {
        fun build(path: String): String {
            val encoded = URLEncoder.encode(path, "UTF-8")
            return "browse/$encoded"
        }

        const val ARG_PATH = "path"
    }
    data object Player : AListRoute("player/{path}") {
        fun build(path: String): String {
            val encoded = URLEncoder.encode(path, "UTF-8")
            return "player/$encoded"
        }

        const val ARG_PATH = "path"
    }
}

@Composable
fun AListNavGraph(startDestination: String = AListRoute.Login.route) {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AListRoute.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(AListRoute.Home.route) {
                        popUpTo(AListRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AListRoute.Home.route) {
            HomeScreen(
                onCategoryClick = { path ->
                    navController.navigate(AListRoute.Browse.build(path))
                },
                onLogout = {
                    sessionViewModel.logout()
                    navController.navigate(AListRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AListRoute.Browse.route,
            arguments = listOf(navArgument(AListRoute.Browse.ARG_PATH) { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedPath = backStackEntry.arguments?.getString(AListRoute.Browse.ARG_PATH) ?: "/"
            val path = URLDecoder.decode(encodedPath, "UTF-8")
            BrowseScreen(
                path = path,
                onFolderClick = { folderPath ->
                    navController.navigate(AListRoute.Browse.build(folderPath))
                },
                onVideoClick = { videoPath ->
                    navController.navigate(AListRoute.Player.build(videoPath))
                },
                onBack = {
                    if (!navController.popBackStack()) {
                        // 已在根目录，跳到首页
                        navController.navigate(AListRoute.Home.route) {
                            popUpTo(AListRoute.Home.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = AListRoute.Player.route,
            arguments = listOf(navArgument(AListRoute.Player.ARG_PATH) { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedPath = backStackEntry.arguments?.getString(AListRoute.Player.ARG_PATH) ?: ""
            val path = URLDecoder.decode(encodedPath, "UTF-8")
            PlayerScreen(
                videoPath = path,
                onBack = { navController.popBackStack() }
            )
        }
    }
}