package id.ruangbaraya.publicspace.main.jelajahi

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import id.ruangbaraya.publicspace.main.jelajahi.components.TempatCard
import id.ruangbaraya.publicspace.navigation.Screen
import androidx.compose.foundation.BorderStroke
// PERUBAHAN: Import komponen TopAppBar yang bisa digunakan kembali
import id.ruangbaraya.publicspace.main.components.MainTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JelajahiScreen(
    navController: NavController,
    jelajahiViewModel: JelajahiViewModel = viewModel()
) {
    val uiState by jelajahiViewModel.uiState.collectAsState()
    val categories = listOf("Semua", "Taman", "Olahraga", "Sejarah", "Kuliner")
    val customGreen = Color(0xFF10B981)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val isGranted = permissions.values.all { it }
            jelajahiViewModel.onPermissionResult(isGranted)
        }
    )

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        )
    }

    Scaffold(
        topBar = {
            // PERUBAHAN: Mengganti TopAppBar lama dengan komponen baru
            MainTopAppBar()
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Search dan Filter
            item {
                Column {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = { jelajahiViewModel.onSearchQueryChanged(it) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cari taman, alun-alun...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ikon Cari") },
                        singleLine = true,
                        shape = RoundedCornerShape(50)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { category ->
                            val isSelected = uiState.selectedCategory == category
                            FilterChip(
                                selected = isSelected,
                                onClick = { jelajahiViewModel.onCategorySelected(category) },
                                label = { Text(category) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = customGreen,
                                    selectedLabelColor = Color.White
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) customGreen else MaterialTheme.colorScheme.outline
                                )
                            )

                        }
                    }
                }
            }

            // Judul Rekomendasi
            item {
                Text(
                    text = "Rekomendasi Terdekat",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Konten Utama
            when {
                uiState.isLoading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 50.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                uiState.error != null -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(text = "Error: ${uiState.error}")
                        }
                    }
                }
                uiState.filteredTempatList.isEmpty() && !uiState.isLoading -> {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 50.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tempat tidak ditemukan",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray
                            )
                        }
                    }
                }
                else -> {
                    items(uiState.filteredTempatList) { tempat ->
                        TempatCard(
                            tempat = tempat,
                            onClick = {
                                navController.navigate(Screen.DetailTempat.createRoute(tempat.id))
                            }
                        )
                    }
                }
            }
        }
    }
}