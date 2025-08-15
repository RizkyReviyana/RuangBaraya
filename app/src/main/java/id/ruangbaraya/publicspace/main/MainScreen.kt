package id.ruangbaraya.publicspace.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.ruangbaraya.publicspace.auth.AuthViewModel
import id.ruangbaraya.publicspace.main.acara.AcaraScreen
import id.ruangbaraya.publicspace.main.acara.detail.AcaraDetailScreen
import id.ruangbaraya.publicspace.main.components.BottomNavigationBar
import id.ruangbaraya.publicspace.main.detail.DetailScreen
import id.ruangbaraya.publicspace.main.detail.GaleriScreen
import id.ruangbaraya.publicspace.main.jelajahi.JelajahiScreen
import id.ruangbaraya.publicspace.main.peta.PetaScreen
import id.ruangbaraya.publicspace.main.profil.BantuanScreen
import id.ruangbaraya.publicspace.main.profil.EditProfilScreen
import id.ruangbaraya.publicspace.main.profil.PengaturanScreen
import id.ruangbaraya.publicspace.main.profil.ProfilScreen
import id.ruangbaraya.publicspace.main.profil.TentangScreen
import id.ruangbaraya.publicspace.main.profil.UbahPasswordScreen
import id.ruangbaraya.publicspace.navigation.Screen

@Composable
fun MainScreen(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomNavigationBar(navController = navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Jelajahi.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Rute Utama
            composable(Screen.Jelajahi.route) {
                JelajahiScreen(navController = navController)
            }
            composable(Screen.Peta.route) {
                PetaScreen(navController = navController)
            }
            composable(Screen.Acara.route) {
                AcaraScreen(navController = navController)
            }
            composable(Screen.Profil.route) {
                ProfilScreen(
                    authViewModel = authViewModel,
                    navController = navController
                )
            }

            // Rute Detail
            composable(
                route = Screen.DetailTempat.route,
                arguments = listOf(navArgument("tempatId") { type = NavType.StringType })
            ) {
                DetailScreen(navController = navController)
            }
            composable(
                route = Screen.DetailAcara.route,
                arguments = listOf(navArgument("acaraId") { type = NavType.StringType })
            ) {
                AcaraDetailScreen(navController = navController)
            }
            composable(
                route = Screen.GaleriFoto.route,
                arguments = listOf(navArgument("tempatId") { type = NavType.StringType })
            ) {
                GaleriScreen(navController = navController)
            }

            // Rute dari Halaman Pengaturan
            composable(Screen.Pengaturan.route) {
                PengaturanScreen(
                    navController = navController,
                    authViewModel = authViewModel
                )
            }
            composable(Screen.EditProfil.route) {
                EditProfilScreen(navController = navController)
            }
            composable(Screen.UbahPassword.route) {
                UbahPasswordScreen(navController = navController, authViewModel = authViewModel)
            }
            composable(Screen.Bantuan.route) {
                BantuanScreen(navController = navController)
            }
            composable(Screen.Tentang.route) {
                TentangScreen(navController = navController)
            }
        }
    }
}