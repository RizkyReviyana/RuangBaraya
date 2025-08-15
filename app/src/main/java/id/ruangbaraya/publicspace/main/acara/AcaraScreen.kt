package id.ruangbaraya.publicspace.main.acara

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import id.ruangbaraya.publicspace.main.acara.components.AcaraCard
import id.ruangbaraya.publicspace.main.components.MainTopAppBar
import id.ruangbaraya.publicspace.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcaraScreen(
    navController: NavController,
    acaraViewModel: AcaraViewModel = viewModel()
) {
    val uiState by acaraViewModel.uiState.collectAsState()
    val customGreen = Color(0xFF10B981)

    Scaffold(
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Judul Kalender Acara
            Text(
                text = "Kalender Acara",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Lihat dan ikuti berbagai acara komunitas yang akan datang.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            // PERUBAHAN: Mengembalikan filter "Minggu Ini" dan "Bulan Ini"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeFilterChip(
                    text = "Minggu Ini",
                    isSelected = uiState.selectedTimeFilter == TimeFilter.MINGGU_INI,
                    onClick = { acaraViewModel.setTimeFilter(TimeFilter.MINGGU_INI) },
                    modifier = Modifier.weight(1f)
                )
                TimeFilterChip(
                    text = "Bulan Ini",
                    isSelected = uiState.selectedTimeFilter == TimeFilter.BULAN_INI,
                    onClick = { acaraViewModel.setTimeFilter(TimeFilter.BULAN_INI) },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { /* TODO: Implement date picker */ }) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Pilih Tanggal",
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Konten Acara
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Error: ${uiState.error}")
                    }
                }
                uiState.acaraList.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Tidak ada acara untuk filter ini.")
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(uiState.acaraList) { acara ->
                            AcaraCard(
                                acara = acara,
                                onClick = {
                                    navController.navigate(Screen.DetailAcara.createRoute(acara.id))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Composable untuk tombol filter dikembalikan
@Composable
private fun TimeFilterChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customGreen = Color(0xFF10B981)
    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) customGreen else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isSelected) 2.dp else 0.dp),
        border = if (!isSelected) BorderStroke(1.dp, Color.LightGray) else null,
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(text)
    }
}