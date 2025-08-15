package id.ruangbaraya.publicspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import id.ruangbaraya.publicspace.auth.AuthScreen
import id.ruangbaraya.publicspace.auth.AuthViewModel
import id.ruangbaraya.publicspace.main.MainScreen // <- IMPORT BARU
import id.ruangbaraya.publicspace.ui.theme.RuangBarayaTheme

import id.ruangbaraya.publicspace.main.MainScreen

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RuangBarayaTheme {
                val uiState by authViewModel.uiState.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (uiState.isLoggedIn) {
                        // Teruskan authViewModel ke MainScreen
                        MainScreen(authViewModel = authViewModel)
                    } else {
                        AuthScreen(onLoginSuccess = {})
                    }
                }
            }
        }
    }
}