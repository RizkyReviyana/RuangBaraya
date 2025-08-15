package id.ruangbaraya.publicspace.main.acara.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import id.ruangbaraya.publicspace.main.acara.model.Acara
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcaraCard(
    acara: Acara,
    onClick: () -> Unit
) {
    val timeFormatter = SimpleDateFormat("HH:mm", Locale("id", "ID"))
    val fullDateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

    // PERUBAHAN: Menggunakan Card dengan Column untuk tata letak vertikal
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column {
            // Bagian Gambar
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(acara.urlGambar)
                    .crossfade(true)
                    .build(),
                contentDescription = "Gambar ${acara.nama}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )

            // Bagian Teks Konten
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Judul Acara
                Text(
                    text = acara.nama,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Info Waktu
                InfoRow(
                    icon = Icons.Default.Schedule,
                    text = acara.waktuMulai?.let { fullDateFormatter.format(it) } ?: "Tanggal tidak tersedia"
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Info Lokasi
                InfoRow(
                    icon = Icons.Default.LocationOn,
                    text = acara.namaTempat
                )
            }
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}