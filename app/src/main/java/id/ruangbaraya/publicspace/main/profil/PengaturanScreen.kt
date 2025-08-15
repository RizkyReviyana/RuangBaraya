package id.ruangbaraya.publicspace.main.profil

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import id.ruangbaraya.publicspace.auth.AuthViewModel
import id.ruangbaraya.publicspace.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaturanScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Bagian Akun
            item {
                SectionTitle(title = "Akun")
                Spacer(modifier = Modifier.height(8.dp))
                SettingItem(
                    icon = Icons.Default.AccountCircle,
                    text = "Edit Profil",
                    onClick = { navController.navigate(Screen.EditProfil.route) }
                )
                SettingItem(
                    icon = Icons.Default.Lock,
                    text = "Ubah Password",
                    onClick = { navController.navigate(Screen.UbahPassword.route) }
                )
            }

            // Bagian Lainnya
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle(title = "Lainnya")
                Spacer(modifier = Modifier.height(8.dp))
                SettingItem(
                    icon = Icons.Default.HelpOutline,
                    text = "Bantuan & Dukungan",
                    onClick = { navController.navigate(Screen.Bantuan.route) }
                )
                SettingItem(
                    icon = Icons.Default.Info,
                    text = "Tentang Aplikasi",
                    onClick = { navController.navigate(Screen.Tentang.route) }
                )
            }

            // Tombol Logout
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        authViewModel.logout()
                        // Membersihkan riwayat navigasi dan kembali ke halaman awal
                        navController.navigate(Screen.Jelajahi.route) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text("Logout")
                }
            }
        }
    }
}

@Composable
private fun SettingItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}