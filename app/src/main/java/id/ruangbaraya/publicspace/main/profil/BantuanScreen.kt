package id.ruangbaraya.publicspace.main.profil

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BantuanScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bantuan & Dukungan") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Text("Pertanyaan Umum (FAQ)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            item {
                FaqItem(
                    question = "Bagaimana cara menambahkan ulasan?",
                    answer = "Anda dapat menambahkan ulasan dari halaman Detail Tempat. Cukup gulir ke bawah dan tekan tombol 'Tulis Ulasan'."
                )
                FaqItem(
                    question = "Apakah saya bisa menggunakan aplikasi tanpa login?",
                    answer = "Ya, Anda bisa masuk sebagai 'Tamu' untuk menjelajahi tempat dan acara. Namun, fitur seperti memberi ulasan dan favorit memerlukan akun terdaftar."
                )
            }
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                Text("Kontak Kami", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Jika Anda memiliki pertanyaan lebih lanjut, silakan hubungi kami di support@aksesruang.com", modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun FaqItem(question: String, answer: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(question, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
        Text(answer, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}