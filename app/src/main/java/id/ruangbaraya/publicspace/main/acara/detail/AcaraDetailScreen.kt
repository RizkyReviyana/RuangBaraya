package id.ruangbaraya.publicspace.main.acara.detail

import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import id.ruangbaraya.publicspace.main.acara.model.Acara
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcaraDetailScreen(
    navController: NavController,
    viewModel: AcaraDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Acara") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        // PERUBAHAN: Mengganti Box dengan LazyColumn untuk konten yang bisa di-scroll
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                uiState.error != null -> {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Error: ${uiState.error}")
                        }
                    }
                }
                uiState.acara != null -> {
                    val acara = uiState.acara!!

                    // PERUBAHAN: Menambahkan item untuk gambar utama
                    item {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(acara.urlGambar).crossfade(true).build(),
                            contentDescription = "Gambar ${acara.nama}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                    }

                    // Konten detail acara
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(acara.nama, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Diselenggarakan oleh: ${acara.penyelenggara}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(24.dp))

                            Text("Lokasi & Waktu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow(icon = Icons.Default.LocationOn, text = acara.namaTempat)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow(icon = Icons.Default.Schedule, text = formatDateTimeRange(acara.waktuMulai, acara.waktuSelesai))

                            Spacer(modifier = Modifier.height(24.dp))

                            Text("Deskripsi Acara", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(acara.deskripsi, style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(24.dp))

                            // Tombol Aksi
                            Button(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_INSERT).apply {
                                        data = CalendarContract.Events.CONTENT_URI
                                        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, acara.waktuMulai?.time)
                                        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, acara.waktuSelesai?.time)
                                        putExtra(CalendarContract.Events.TITLE, acara.nama)
                                        putExtra(CalendarContract.Events.EVENT_LOCATION, acara.namaTempat)
                                        putExtra(CalendarContract.Events.DESCRIPTION, acara.deskripsi)
                                    }
                                    context.startActivity(intent)
                                    showSuccessDialog = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null)
                                Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                                Text("Tambahkan ke Kalender")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    acara.lokasi?.let {
                                        val gmmIntentUri = Uri.parse("geo:${it.latitude},${it.longitude}?q=${Uri.encode(acara.namaTempat)}")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                        mapIntent.setPackage("com.google.android.apps.maps")
                                        context.startActivity(mapIntent)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = acara.lokasi != null
                            ) {
                                Text("Lihat di Peta")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Berhasil Ditambahkan!") },
            text = { Text("\"${uiState.acara?.nama}\" telah ditambahkan ke kalender Anda.") },
            confirmButton = {
                Button(onClick = { showSuccessDialog = false }) {
                    Text("OK")
                }
            },
            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) }
        )
    }
}


@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
    }
}

private fun formatDateTimeRange(start: Date?, end: Date?): String {
    if (start == null) return "Waktu tidak tersedia"
    val startDate = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(start)
    val startTime = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(start)
    val endTime = end?.let { SimpleDateFormat("HH:mm", Locale("id", "ID")).format(it) } ?: "Selesai"
    return "$startDate  |  $startTime - $endTime WIB"
}