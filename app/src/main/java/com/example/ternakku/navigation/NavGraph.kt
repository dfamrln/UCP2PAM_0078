package com.example.ternakku.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.ui.screen.HewanDetailScreen
import com.example.ternakku.ui.screen.HewanFormScreen
import com.example.ternakku.ui.screen.HewanListScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.screen.RegisterScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.SessionState
import com.example.ternakku.ui.viewmodel.ViewModelFactory

private const val KEY_PESAN_REGISTER = "pesan_register"
private const val KEY_PESAN_LIST = "pesan_list"

@Composable
fun NavGraph() {
    // ViewModel ini hidup selama Activity dan memantau status sesi.
    val sessionViewModel: AuthViewModel = viewModel(factory = ViewModelFactory.factory)
    val session by sessionViewModel.sessionState.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        if (session == SessionState.Checking) {
            Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            AppNavHost(session, onLogout = sessionViewModel::logout)
        }
    }
}

@Composable
private fun AppNavHost(session: SessionState, onLogout: () -> Unit) {
    val navController = rememberNavController()

    // Start destination ditentukan sekali dari token yang tersimpan.
    val startDestination = rememberSaveable {
        if (session == SessionState.LoggedIn) Routes.HEWAN_LIST else Routes.LOGIN
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) { entry ->
            val pesan by entry.savedStateHandle
                .getStateFlow<String?>(KEY_PESAN_REGISTER, null)
                .collectAsState()
            LoginScreen(
                viewModel = viewModel(factory = ViewModelFactory.factory),
                infoMessage = pesan,
                onRegisterClick = {
                    entry.savedStateHandle[KEY_PESAN_REGISTER] = null
                    navController.navigate(Routes.REGISTER) { launchSingleTop = true }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = viewModel(factory = ViewModelFactory.factory),
                onRegistered = { message ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KEY_PESAN_REGISTER, message)
                    navController.popBackStack(Routes.LOGIN, inclusive = false)
                },
                onLoginClick = { navController.popBackStack(Routes.LOGIN, inclusive = false) }
            )
        }

        composable(Routes.HEWAN_LIST) { entry ->
            val pesan by entry.savedStateHandle
                .getStateFlow<String?>(KEY_PESAN_LIST, null)
                .collectAsState()
            HewanListScreen(
                viewModel = viewModel(factory = ViewModelFactory.factory),
                infoMessage = pesan,
                onInfoShown = { entry.savedStateHandle[KEY_PESAN_LIST] = null },
                onAddClick = {
                    navController.navigate(Routes.hewanForm()) { launchSingleTop = true }
                },
                onHewanClick = { id ->
                    navController.navigate(Routes.hewanDetail(id)) { launchSingleTop = true }
                },
                onLogout = onLogout
            )
        }

        composable(
            route = Routes.HEWAN_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { entry ->
            val hewanId = entry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: return@composable
            HewanDetailScreen(
                viewModel = viewModel(factory = ViewModelFactory.factory),
                onBack = { navController.popBackStack(Routes.HEWAN_LIST, inclusive = false) },
                onEditClick = {
                    navController.navigate(Routes.hewanForm(hewanId)) { launchSingleTop = true }
                },
                onDeleted = { message ->
                    // Daftar memuat ulang sendiri saat tampil lagi; pesan ditampilkan di sana.
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KEY_PESAN_LIST, message)
                    navController.popBackStack(Routes.HEWAN_LIST, inclusive = false)
                }
            )
        }

        composable(
            route = Routes.HEWAN_FORM,
            arguments = listOf(
                navArgument(Routes.ARG_HEWAN_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            // popBackStack dengan nama route aman walaupun terpanggil dua kali.
            val kembali: () -> Unit = {
                navController.popBackStack(Routes.HEWAN_FORM, inclusive = true)
            }
            // Daftar dan detail memuat ulang sendiri saat tampil lagi.
            HewanFormScreen(
                viewModel = viewModel(factory = ViewModelFactory.factory),
                onBack = kembali,
                onSaved = kembali
            )
        }
    }

    // Satu tempat untuk berpindah saat login, logout, atau token dihapus karena 401/403.
    LaunchedEffect(session) {
        val route = navController.currentDestination?.route
        val diLayarAuth = route == Routes.LOGIN || route == Routes.REGISTER
        val tujuan = when {
            session == SessionState.LoggedIn && diLayarAuth -> Routes.HEWAN_LIST
            session == SessionState.LoggedOut && !diLayarAuth -> Routes.LOGIN
            else -> null
        }
        if (tujuan != null) {
            navController.navigate(tujuan) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}
