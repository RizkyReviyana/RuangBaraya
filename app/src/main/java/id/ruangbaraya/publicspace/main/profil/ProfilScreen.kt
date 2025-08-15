package id.ruangbaraya.publicspace.main.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import id.ruangbaraya.publicspace.auth.AuthViewModel
import id.ruangbaraya.publicspace.main.profil.model.Aktivitas
import id.ruangbaraya.publicspace.navigation.Screen
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun ProfilScreen(
    authViewModel: AuthViewModel,
    navController: NavController,
    profilViewModel: ProfilViewModel = viewModel()
) {
    val uiState by profilViewModel.uiState.collectAsState()
    val customGreen = Color(0xFF10B981)

    // Memuat ulang data setiap kali layar ini ditampilkan atau status login berubah
    LaunchedEffect(Unit, authViewModel.uiState.collectAsState().value.isLoggedIn) {
        profilViewModel.loadUserProfile()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
    ) {
        // Header Profil
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = uiState.displayName.take(1).uppercase(), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = uiState.displayName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(text = uiState.email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }

                // Ikon Pengaturan hanya muncul jika pengguna bukan tamu
                if (!uiState.isGuest) {
                    IconButton(onClick = { navController.navigate(Screen.Pengaturan.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Pengaturan")
                    }
                }
            }
        }

        // Memisahkan tampilan untuk Akun Tamu dan Pengguna Terdaftar
        if (uiState.isGuest) {
            // Tampilan untuk Akun Tamu
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Anda masuk sebagai Tamu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Daftarkan akun untuk menyimpan ulasan dan tempat favorit Anda.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
                        Button(
                            onClick = { authViewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = customGreen)
                        ) {
                            Text("Daftar atau Login Sekarang")
                        }
                    }
                }
            }
        } else {
            // Tampilan untuk Pengguna Terdaftar
            // 1. Statistik Pengguna
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatCard(label = "Ulasan Dibuat", count = uiState.jumlahUlasan, color = customGreen.copy(alpha = 0.2f), modifier = Modifier.weight(1f))
                    StatCard(label = "Tempat Favorit", count = uiState.tempatFavorit, color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f), modifier = Modifier.weight(1f))
                }
            }

            // 2. Judul Aktivitas Terbaru
            item {
                SectionTitle(title = "Aktivitas Terbaru")
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 3. Daftar Aktivitas
            if (uiState.aktivitasTerbaru.isEmpty()) {
                item {
                    Text("Belum ada aktivitas.", modifier = Modifier.padding(vertical = 8.dp), color = Color.Gray)
                }
            } else {
                items(uiState.aktivitasTerbaru) { aktivitas ->
                    ActivityItem(
                        icon = if (aktivitas.tipe == "ulasan") Icons.Default.Star else Icons.Default.Favorite,
                        text = aktivitas.teks,
                        timestamp = aktivitas.createdAt?.let { formatRelativeDate(it) } ?: ""
                    )
                }
            }
        }
    }
}

private fun formatRelativeDate(date: java.util.Date): String {
    val now = java.util.Date()
    val diffInMillis = now.time - date.time
    val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)

    return when {
        diffInDays < 1 -> "Hari ini"
        diffInDays < 2 -> "Kemarin"
        diffInDays < 7 -> "$diffInDays hari lalu"
        else -> {
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            sdf.format(date)
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun ActivityItem(icon: ImageVector, text: String, timestamp: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
            Text(timestamp, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
fun StatCard(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .padding(vertical = 24.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}