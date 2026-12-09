package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.screen.DetailScreen
import com.example.ternakku.ui.screen.FormScreen
import com.example.ternakku.ui.screen.HomeScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.SessionViewModel

@Composable
fun TernakNavHost(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()

    when (val loggedIn = isLoggedIn) {
        null -> LoadingView() // masih membaca token dari DataStore

        else -> {
            // Halaman awal ditentukan sekali: ada token -> Home, tidak ada -> Login
            val startDestination = remember { if (loggedIn) Routes.HOME else Routes.LOGIN }

            NavHost(navController = navController, startDestination = startDestination) {
                composable(Routes.LOGIN) {
                    LoginScreen(onRegisterClick = { navController.navigate(Routes.REGISTER) })
                }
                composable(Routes.REGISTER) {
                    RegisterScreen(
                        onBack = { navController.popBackStack() },
                        onRegisterSuccess = { navController.popBackStack() }
                    )
                }
                composable(Routes.HOME) {
                    HomeScreen(
                        onAddClick = { navController.navigate(Routes.form()) },
                        onItemClick = { id -> navController.navigate(Routes.detail(id)) }
                    )
                }
                composable(
                    route = Routes.DETAIL,
                    arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
                ) {
                    DetailScreen(
                        onBack = { navController.popBackStack() },
                        onEdit = { id -> navController.navigate(Routes.form(id)) },
                        onDeleted = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Routes.FORM,
                    arguments = listOf(navArgument(Routes.ARG_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    })
                ) {
                    FormScreen(
                        onBack = { navController.popBackStack() },
                        onSaved = { navController.popBackStack() }
                    )
                }
            }

            // Sesi menentukan halaman: login berhasil -> Home, token dihapus (logout/kedaluwarsa) -> Login
            LaunchedEffect(loggedIn) {
                val currentRoute = navController.currentDestination?.route
                val onAuthScreen = currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER
                if (loggedIn && onAuthScreen) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                } else if (!loggedIn && !onAuthScreen) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            }
        }
    }
}
