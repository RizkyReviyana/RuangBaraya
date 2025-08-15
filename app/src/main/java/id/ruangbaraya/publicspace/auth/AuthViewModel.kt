package id.ruangbaraya.publicspace.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthUIState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val passwordError: String? = null,
    val infoMessage: String? = null,
    val isLoggedIn: Boolean = false,
    // State untuk proses ubah password
    val isUpdatingPassword: Boolean = false,
    val passwordUpdateMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth
    private val _uiState = MutableStateFlow(AuthUIState())
    val uiState = _uiState.asStateFlow()

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val currentUser = auth.currentUser
        // Dianggap login jika user tidak null DAN bukan akun anonim/tamu
        _uiState.value = AuthUIState(isLoggedIn = currentUser != null)
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(error = "Email dan password tidak boleh kosong.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, passwordError = null) }
            try {
                auth.signInWithEmailAndPassword(email, pass).await()
                _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is FirebaseAuthInvalidCredentialsException -> "Email atau password salah. Silakan coba lagi."
                    else -> e.message ?: "Terjadi error."
                }
                _uiState.update { it.copy(isLoading = false, error = errorMessage) }
            }
        }
    }

    fun register(username: String, email: String, pass: String) {
        if (username.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.update { it.copy(error = "Semua kolom wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val result = auth.createUserWithEmailAndPassword(email, pass).await()
                result.user?.let { user ->
                    val profileUpdates = userProfileChangeRequest {
                        displayName = username
                    }
                    user.updateProfile(profileUpdates).await()
                }
                _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun signInAsGuest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                auth.signInAnonymously().await()
                _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(error = "Email tidak boleh kosong.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                auth.sendPasswordResetEmail(email).await()
                _uiState.update { it.copy(isLoading = false, infoMessage = "Link reset password telah dikirim ke email Anda.") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingPassword = true, passwordUpdateMessage = null) }
            try {
                val user = auth.currentUser!!
                val credential = EmailAuthProvider.getCredential(user.email!!, currentPassword)

                // 1. Re-autentikasi pengguna dengan password saat ini
                user.reauthenticate(credential).await()

                // 2. Jika berhasil, perbarui ke password baru
                user.updatePassword(newPassword).await()

                _uiState.update { it.copy(isUpdatingPassword = false, passwordUpdateMessage = "Password berhasil diperbarui!") }
            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is FirebaseAuthInvalidCredentialsException -> "Password saat ini salah."
                    else -> e.message ?: "Terjadi error tidak diketahui."
                }
                _uiState.update { it.copy(isUpdatingPassword = false, passwordUpdateMessage = "Gagal: $errorMessage") }
            }
        }
    }

    fun logout() {
        auth.signOut()
        _uiState.update { AuthUIState(isLoggedIn = false) } // Reset state ke awal
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, infoMessage = null, passwordError = null, passwordUpdateMessage = null) }
    }
}