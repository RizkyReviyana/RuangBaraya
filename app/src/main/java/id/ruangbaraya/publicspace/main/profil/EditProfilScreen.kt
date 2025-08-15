package id.ruangbaraya.publicspace.main.profil

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfilScreen(
    navController: NavController,
    profilViewModel: ProfilViewModel = viewModel()
) {
    val uiState by profilViewModel.uiState.collectAsState()
    var username by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Inisialisasi text field dengan nama pengguna saat ini
    LaunchedEffect(uiState.displayName) {
        if (username.isEmpty()) {
            username = uiState.displayName
        }
    }

    // Tampilkan pesan sukses/error
    LaunchedEffect(uiState.updateMessage) {
        uiState.updateMessage?.let {
            scope.launch {
                snackbarHostState.showSnackbar(it)
                profilViewModel.clearUpdateMessage()
                navController.popBackStack() // Kembali ke pengaturan setelah sukses
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Edit Profil") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = uiState.email,
                onValueChange = {},
                label = { Text("Email (tidak bisa diubah)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = false, // Email tidak bisa diubah
                singleLine = true
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { profilViewModel.updateDisplayName(username) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isUpdating && username != uiState.displayName
            ) {
                if (uiState.isUpdating) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan Perubahan")
                }
            }
        }
    }
}