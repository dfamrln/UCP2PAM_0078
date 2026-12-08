package com.example.ternakku

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.route.DestinasiDetail
import com.example.ternakku.route.DestinasiEdit
import com.example.ternakku.route.DestinasiEntry
import com.example.ternakku.route.DestinasiHome
import com.example.ternakku.route.DestinasiLogin
import com.example.ternakku.route.DestinasiRegister
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.EditHewanScreen
import com.example.ternakku.view.EntryHewanScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.SesiViewModel
import com.example.ternakku.viewmodel.StatusSesi

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
    // Hidup selama Activity, memantau apakah token masih tersimpan.
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Surface(modifier = modifier.fillMaxSize()) {
        if (sesiViewModel.statusSesi == StatusSesi.Memeriksa) {
            // Token sedang dibaca dari DataStore.
            Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            HostNavigasi(
                navController = navController,
                statusSesi = sesiViewModel.statusSesi,
                onLogout = sesiViewModel::logout
            )
        }
    }
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    statusSesi: StatusSesi,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Halaman awal ditentukan sekali dari token yang tersimpan.
    val startDestination = rememberSaveable {
        if (statusSesi == StatusSesi.Masuk) DestinasiHome.route else DestinasiLogin.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                navigateToRegister = {
                    navController.navigate(DestinasiRegister.route) { launchSingleTop = true }
                }
            )
        }
        composable(DestinasiRegister.route) {
            RegisterScreen(
                navigateBack = { navController.popBackStack(DestinasiLogin.route, inclusive = false) }
            )
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route) { launchSingleTop = true }
                },
                navigateToItemDetail = {
                    navController.navigate("${DestinasiDetail.route}/$it") { launchSingleTop = true }
                },
                onLogout = onLogout
            )
        }
        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                // popBackStack dengan nama route aman walaupun terpanggil dua kali.
                navigateBack = { navController.popBackStack(DestinasiEntry.route, inclusive = true) }
            )
        }
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailHewanScreen(
                navigateToEditItem = {
                    navController.navigate("${DestinasiEdit.route}/$it") { launchSingleTop = true }
                },
                navigateBack = { navController.popBackStack(DestinasiHome.route, inclusive = false) }
            )
        }
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditHewanScreen(
                navigateBack = {
                    navController.popBackStack(DestinasiEdit.routeWithArgs, inclusive = true)
                }
            )
        }
    }

    // Satu tempat untuk berpindah saat login, logout, atau token ditolak server (401/403).
    LaunchedEffect(statusSesi) {
        val route = navController.currentDestination?.route
        val diHalamanAuth = route == DestinasiLogin.route || route == DestinasiRegister.route
        val tujuan = when {
            statusSesi == StatusSesi.Masuk && diHalamanAuth -> DestinasiHome.route
            statusSesi == StatusSesi.Keluar && !diHalamanAuth -> DestinasiLogin.route
            else -> null
        }
        if (tujuan != null) {
            navController.navigate(tujuan) {
                // Hapus semua halaman sebelumnya agar tombol Back tidak kembali ke halaman lama.
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}
