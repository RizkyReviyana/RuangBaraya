package id.ruangbaraya.publicspace.main.peta

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import id.ruangbaraya.publicspace.main.components.MainTopAppBar
import id.ruangbaraya.publicspace.navigation.Screen

@Composable
fun PetaScreen(
    navController: NavController,
    petaViewModel: PetaViewModel = viewModel()
) {
    val uiState by petaViewModel.uiState.collectAsState()
    var hasLocationPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            hasLocationPermission = permissions.values.all { it }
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

    // PERUBAHAN: Menggunakan Scaffold untuk menambahkan TopAppBar
    Scaffold(
        topBar = {
            MainTopAppBar() // Memanggil komponen TopAppBar yang bisa digunakan kembali
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                // Menerapkan padding dari Scaffold agar konten tidak tertutup TopAppBar
                .padding(paddingValues)
        ) {
            if (hasLocationPermission) {
                val bandungCenter = LatLng(-6.9175, 107.6191)
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(bandungCenter, 12f)
                }

                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true),
                    uiSettings = MapUiSettings(zoomControlsEnabled = false)
                ) {
                    uiState.tempatList.forEach { tempat ->
                        tempat.lokasi?.let { geoPoint ->
                            Marker(
                                state = MarkerState(position = LatLng(geoPoint.latitude, geoPoint.longitude)),
                                title = tempat.nama,
                                snippet = tempat.alamat,
                                onInfoWindowClick = {
                                    navController.navigate(Screen.DetailTempat.createRoute(tempat.id))
                                }
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Izin lokasi diperlukan untuk menampilkan peta.")
                }
            }
        }
    }
}