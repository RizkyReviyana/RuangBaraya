// AcaraDetailViewModel.kt

package id.ruangbaraya.publicspace.main.acara.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import id.ruangbaraya.publicspace.main.acara.model.Acara
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AcaraDetailUiState(
    val isLoading: Boolean = true,
    val acara: Acara? = null,
    val error: String? = null,
    // PERUBAHAN: State baru untuk fitur "Tertarik"
    val isInterested: Boolean = false,
    val interestedCount: Int = 0
)

class AcaraDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val acaraId: String = checkNotNull(savedStateHandle["acaraId"])
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    private val _uiState = MutableStateFlow(AcaraDetailUiState())
    val uiState = _uiState.asStateFlow()

    init {
        fetchAcaraDetails()
    }

    private fun fetchAcaraDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val snapshot = db.collection("acara").document(acaraId).get().await()
                val acara = snapshot.toObject(Acara::class.java)?.copy(id = snapshot.id)
                val pesertaIds = snapshot.get("pesertaIds") as? List<*> ?: emptyList<Any>()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        acara = acara,
                        // PERUBAHAN: Set status awal tombol tertarik
                        isInterested = auth.currentUser?.uid in pesertaIds,
                        interestedCount = pesertaIds.size
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    // PERUBAHAN: Fungsi baru untuk menangani klik tombol "Tertarik"
    fun toggleInterest() {
        val userId = auth.currentUser?.uid ?: return
        // Akun tamu tidak bisa menggunakan fitur ini
        if (auth.currentUser?.isAnonymous == true) {
            _uiState.update { it.copy(error = "Silakan login untuk mengikuti acara.") }
            return
        }

        viewModelScope.launch {
            val docRef = db.collection("acara").document(acaraId)
            try {
                if (_uiState.value.isInterested) {
                    // Jika sudah tertarik, batalkan
                    docRef.update("pesertaIds", FieldValue.arrayRemove(userId)).await()
                } else {
                    // Jika belum, tandai tertarik
                    docRef.update("pesertaIds", FieldValue.arrayUnion(userId)).await()
                }
                // Muat ulang data untuk mendapatkan jumlah terbaru
                fetchAcaraDetails()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}