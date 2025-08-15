package id.ruangbaraya.publicspace.main.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import id.ruangbaraya.publicspace.main.detail.components.PhotoGallery
import id.ruangbaraya.publicspace.main.detail.components.ReviewForm
import id.ruangbaraya.publicspace.main.detail.components.UlasanCard
import id.ruangbaraya.publicspace.main.jelajahi.model.Tempat
import id.ruangbaraya.publicspace.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    navController: NavController,
    detailViewModel: DetailViewModel = viewModel()
) {
    val uiState by detailViewModel.uiState.collectAsState()
    var showReviewForm by remember { mutableStateOf(false) }
    var showAllReviews by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val customGreen = Color(0xFF10B981)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Lokasi") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { detailViewModel.toggleFavorite() }) {
                        Icon(
                            imageVector = if (uiState.isFavorited) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (uiState.isFavorited) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.error != null -> {
                    Text(text = "Error: ${uiState.error}", modifier = Modifier.align(Alignment.Center))
                }
                uiState.tempat != null -> {
                    val tempat = uiState.tempat!!
                    val photoUrls = uiState.ulasanList.mapNotNull { it.urlFotoUlasan }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        // Header Gambar
                        item {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(tempat.urlGambarUtama)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Gambar ${tempat.nama}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                            )
                        }

                        // Info Utama & Deskripsi
                        item {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(text = tempat.nama, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Text(text = tempat.alamat, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFFC107))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "%.1f".format(tempat.ratingRataRata), fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "(${tempat.jumlahUlasan} ulasan)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = tempat.deskripsi, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Justify)
                            }
                        }

                        // Bagian Aksesibilitas
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                Divider(modifier = Modifier.padding(bottom = 16.dp))
                                Text("Aksesibilitas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    if (tempat.aksesibilitas.isEmpty()) {
                                        Text("Informasi aksesibilitas tidak tersedia.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        tempat.aksesibilitas.forEach { (key, info) ->
                                            val (label, icon) = when (key) {
                                                "halte_terdekat" -> "Halte Terdekat" to Icons.Default.DirectionsBus
                                                "jalur_pejalan_kaki" -> "Jalur Pejalan Kaki" to Icons.Default.DirectionsWalk
                                                "akses_disabilitas" -> "Akses Disabilitas" to Icons.Default.WheelchairPickup
                                                else -> key.replaceFirstChar { it.uppercase() } to Icons.Default.CheckCircle
                                            }
                                            val iconColor = when (info.level) {
                                                "sangat_ramah" -> Color(0xFF10B981)
                                                "ramah" -> Color(0xFFF59E0B)
                                                "kurang_ramah" -> Color(0xFFEF4444)
                                                else -> Color.Gray
                                            }
                                            AksesibilitasItem(icon = icon, label = label, description = info.deskripsi, iconColor = iconColor)
                                        }
                                    }
                                }
                            }
                        }

                        // Fasilitas
                        item {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Divider(modifier = Modifier.padding(bottom = 16.dp))
                                Text("Fasilitas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    maxItemsInEachRow = 3
                                ) {
                                    tempat.fasilitas.forEach { namaFasilitas ->
                                        FasilitasItem(nama = namaFasilitas, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Tombol Rute
                        item {
                            Button(
                                onClick = {
                                    tempat.lokasi?.let {
                                        val gmmIntentUri = Uri.parse("google.navigation:q=${it.latitude},${it.longitude}&mode=w")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                        mapIntent.setPackage("com.google.android.apps.maps")
                                        context.startActivity(mapIntent)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = customGreen)
                            ) {
                                Icon(Icons.Default.DirectionsWalk, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Lihat Rute Jalan Kaki")
                            }
                        }

                        // PERUBAHAN: Galeri Pengguna dengan Logika Baru
                        item {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Galeri Pengguna", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                                    // PERUBAHAN: Tampilkan tombol "Lihat Semua" jika total foto lebih dari 4
                                    if (photoUrls.size > 4) {
                                        TextButton(onClick = { navController.navigate(Screen.GaleriFoto.createRoute(tempat.id)) }) {
                                            Text("Lihat Semua", color = customGreen)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                if (photoUrls.isEmpty()) {
                                    Text("Belum ada foto dari pengguna.", color = Color.Gray)
                                } else {
                                    PhotoGallery(
                                        ulasanList = uiState.ulasanList,
                                        onPhotoClick = { /* TODO: Buka gambar full screen */ }
                                    )
                                }
                            }
                        }

                        // PERUBAHAN: Bagian Ulasan dengan Logika Baru
                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Divider(modifier = Modifier.padding(vertical = 16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Ulasan Pengguna (${tempat.jumlahUlasan})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    if (!showReviewForm) {
                                        TextButton(onClick = { showReviewForm = true }) {
                                            Text("Tulis Ulasan", color = customGreen)
                                        }
                                    }
                                }
                            }
                        }

                        if (showReviewForm) {
                            item {
                                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                    ReviewForm(
                                        isSubmitting = uiState.isSubmittingUlasan,
                                        onSubmit = { rating, text, imageUri ->
                                            detailViewModel.submitUlasan(rating, text, imageUri)
                                            showReviewForm = false
                                        }
                                    )
                                }
                            }
                        }

                        if (uiState.ulasanList.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Jadilah yang pertama memberi ulasan!", color = Color.Gray)
                                }
                            }
                        } else {
                            val reviewsToShow = if (showAllReviews) uiState.ulasanList else uiState.ulasanList.take(3)
                            items(reviewsToShow) { ulasan ->
                                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                                    UlasanCard(ulasan = ulasan)
                                }
                            }
                        }

                        if (uiState.ulasanList.size > 3 && !showAllReviews) {
                            item {
                                TextButton(
                                    onClick = { showAllReviews = true },
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                                ) {
                                    Text("Lihat Semua Ulasan", color = customGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FasilitasItem(nama: String, modifier: Modifier = Modifier) {
    val customGreen = Color(0xFF10B981)
    val icon = when (nama.lowercase()) {
        "toilet" -> Icons.Default.Wc
        "mushola" -> Icons.Default.Mosque
        "akses disabilitas" -> Icons.Default.Accessible
        "area kuliner" -> Icons.Default.Fastfood
        "wifi gratis" -> Icons.Default.Wifi
        else -> Icons.Default.CheckCircle
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Icon(imageVector = icon, contentDescription = nama, modifier = Modifier.size(28.dp), tint = customGreen)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = nama, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun AksesibilitasItem(
    icon: ImageVector,
    label: String,
    description: String,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Normal)
            Text(text = description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}