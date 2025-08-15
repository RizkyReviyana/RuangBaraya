package id.ruangbaraya.publicspace.main.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import id.ruangbaraya.publicspace.main.profil.model.Aktivitas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ProfilUiState(
    val displayName: String = "Pengguna",
    val email: String = "Memuat...",
    val jumlahUlasan: Int = 0,
    val tempatFavorit: Int = 0,
    val isGuest: Boolean = false,
    val aktivitasTerbaru: List<Aktivitas> = emptyList(),
    val isUpdating: Boolean = false,
    val updateMessage: String? = null
)

class ProfilViewModel : ViewModel() {

    private val auth = Firebase.auth
    private val db = Firebase.firestore
    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState = _uiState.asStateFlow()

    fun loadUserProfile() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _uiState.update {
                it.copy(
                    displayName = currentUser.displayName ?: "Tamu",
                    email = currentUser.email ?: "Akun Tamu",
                    isGuest = currentUser.isAnonymous
                )
            }
            if (!currentUser.isAnonymous) {
                fetchUserStats(currentUser.uid)
                fetchUserActivities(currentUser.uid)
            } else {
                // Reset statistik jika pengguna adalah tamu
                _uiState.update { it.copy(jumlahUlasan = 0, tempatFavorit = 0, aktivitasTerbaru = emptyList()) }
            }
        }
    }

    private fun fetchUserStats(userId: String) {
        viewModelScope.launch {
            try {
                // Menghitung jumlah ulasan (membutuhkan indeks collection group di Firestore)
                val ulasanSnapshot = db.collectionGroup("ulasan")
                    .whereEqualTo("idPengguna", userId)
                    .get().await()

                // Menghitung jumlah favorit
                val userDoc = db.collection("users").document(userId).get().await()
                val favorites = userDoc.get("favorit") as? List<*> ?: emptyList<Any>()

                _uiState.update { it.copy(
                    jumlahUlasan = ulasanSnapshot.size(),
                    tempatFavorit = favorites.size
                )}

            } catch (e: Exception) {
                // Handle error, misalnya dengan log atau menampilkan pesan
            }
        }
    }

    private fun fetchUserActivities(userId: String) {
        viewModelScope.launch {
            try {
                val aktivitasSnapshot = db.collection("users").document(userId)
                    .collection("aktivitas")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(5)
                    .get().await()

                val activities = aktivitasSnapshot.toObjects(Aktivitas::class.java)
                _uiState.update { it.copy(aktivitasTerbaru = activities) }

            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateDisplayName(newName: String) {
        val currentUser = auth.currentUser ?: return
        if (newName.isBlank() || newName == currentUser.displayName) {
            return // Jangan lakukan apa-apa jika nama kosong atau sama
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true) }
            try {
                val profileUpdates = userProfileChangeRequest {
                    displayName = newName
                }
                currentUser.updateProfile(profileUpdates).await()
                // Muat ulang data profil setelah berhasil
                loadUserProfile()
                _uiState.update { it.copy(isUpdating = false, updateMessage = "Profil berhasil diperbarui!") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isUpdating = false, updateMessage = "Error: ${e.message}") }
            }
        }
    }

    fun clearUpdateMessage() {
        _uiState.update { it.copy(updateMessage = null) }
    }
}