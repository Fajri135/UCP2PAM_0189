package com.example.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.components.LoadingView
import com.example.ternakku.ui.viewmodel.AppViewModelProvider
import com.example.ternakku.ui.viewmodel.SessionViewModel

@Composable
fun TernakNavHost(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()

    when (val loggedIn = isLoggedIn) {
        null -> LoadingView()

        else -> {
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
                composable(Routes.HOME) { PlaceholderScreen("Home") }
                composable(
                    route = Routes.DETAIL,
                    arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
                ) {
                    PlaceholderScreen("Detail")
                }
                composable(
                    route = Routes.FORM,
                    arguments = listOf(navArgument(Routes.ARG_ID) {
                        type = NavType.IntType
                        defaultValue = -1
                    })
                ) {
                    PlaceholderScreen("Form")
                }
            }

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

@Composable
private fun PlaceholderScreen(nama: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Halaman $nama (belum dibuat)")
    }
}