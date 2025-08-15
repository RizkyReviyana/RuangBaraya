package id.ruangbaraya.publicspace.main.detail

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import id.ruangbaraya.publicspace.main.detail.model.Ulasan
import id.ruangbaraya.publicspace.main.jelajahi.model.Tempat
import id.ruangbaraya.publicspace.main.profil.model.Aktivitas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

data class DetailUiState(
    val isLoading: Boolean = true,
    val tempat: Tempat? = null,
    val ulasanList: List<Ulasan> = emptyList(),
    val isFavorited: Boolean = false,
    val isSubmittingUlasan: Boolean = false,
    val error: String? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val db = Firebase.firestore
    private val storage = Firebase.storage
    private val auth = Firebase.auth
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState = _uiState.asStateFlow()

    private val tempatId: String = checkNotNull(savedStateHandle["tempatId"])

    init {
        // Langsung muat data saat ViewModel dibuat
        fetchData(tempatId)
        checkIfFavorited(tempatId)
    }

    private fun fetchData(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Ambil detail tempat dan daftar ulasan
                val tempatSnapshot = db.collection("tempat").document(id).get().await()
                val tempat = tempatSnapshot.toObject(Tempat::class.java)?.copy(id = tempatSnapshot.id)

                val ulasanSnapshot = db.collection("tempat").document(id).collection("ulasan").get().await()
                val ulasanList = ulasanSnapshot.toObjects(Ulasan::class.java).mapIndexed { index, ulasan ->
                    ulasan.copy(id = ulasanSnapshot.documents[index].id)
                }

                _uiState.update { it.copy(isLoading = false, tempat = tempat, ulasanList = ulasanList) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun checkIfFavorited(id: String) {
        val currentUser = auth.currentUser ?: return
        // Tidak perlu cek untuk akun tamu
        if (currentUser.isAnonymous) return

        viewModelScope.launch {
            try {
                val userDoc = db.collection("users").document(currentUser.uid).get().await()
                if (userDoc.exists()) {
                    val favorites = userDoc.get("favorit") as? List<String> ?: emptyList()
                    _uiState.update { it.copy(isFavorited = favorites.contains(id)) }
                }
            } catch (e: Exception) {
                // Abaikan jika user doc belum ada atau error, isFavorited akan tetap false
            }
        }
    }

    fun toggleFavorite() {
        val currentUser = auth.currentUser ?: return
        // Pengguna tamu tidak bisa memfavoritkan tempat
        if (currentUser.isAnonymous) {
            _uiState.update { it.copy(error = "Silakan login untuk memfavoritkan tempat.") }
            return
        }

        val isCurrentlyFavorited = _uiState.value.isFavorited
        val userRef = db.collection("users").document(currentUser.uid)
        val tempatNama = _uiState.value.tempat?.nama ?: "sebuah tempat"

        viewModelScope.launch {
            try {
                val updateTask = if (isCurrentlyFavorited) {
                    userRef.update("favorit", FieldValue.arrayRemove(tempatId))
                } else {
                    userRef.update("favorit", FieldValue.arrayUnion(tempatId))
                }
                updateTask.await()

                // Merekam aktivitas favorit jika berhasil memfavoritkan
                if (!isCurrentlyFavorited) {
                    val aktivitas = Aktivitas(
                        teks = "Menambahkan $tempatNama ke favorit",
                        tipe = "favorit"
                    )
                    db.collection("users").document(currentUser.uid).collection("aktivitas").add(aktivitas)
                }

                _uiState.update { it.copy(isFavorited = !isCurrentlyFavorited) }
            } catch (e: Exception) {
                // Jika dokumen user belum ada, buat dokumen baru dan tambahkan favorit pertama
                if (e.message?.contains("NOT_FOUND") == true) {
                    userRef.set(mapOf("favorit" to listOf(tempatId))).await()
                    _uiState.update { it.copy(isFavorited = true) }
                } else {
                    _uiState.update { it.copy(error = e.message) }
                }
            }
        }
    }

    fun submitUlasan(rating: Int, teks: String, imageUri: Uri?) {
        val currentUser = auth.currentUser ?: return
        // Pengguna tamu tidak bisa memberi ulasan
        if (currentUser.isAnonymous) {
            _uiState.update { it.copy(error = "Silakan login untuk memberi ulasan.") }
            return
        }

        val tempatNama = _uiState.value.tempat?.nama ?: "sebuah tempat"

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingUlasan = true) }
            try {
                var imageUrl: String? = null
                if (imageUri != null) {
                    val imageRef = storage.reference.child("ulasan_images/${UUID.randomUUID()}")
                    imageRef.putFile(imageUri).await()
                    imageUrl = imageRef.downloadUrl.await().toString()
                }

                val ulasan = Ulasan(
                    idPengguna = currentUser.uid,
                    namaPengguna = currentUser.displayName ?: "Pengguna Baru",
                    rating = rating,
                    teksUlasan = teks,
                    urlFotoUlasan = imageUrl
                )

                // Simpan ulasan ke subkoleksi 'ulasan' di dalam tempat
                db.collection("tempat").document(tempatId).collection("ulasan").add(ulasan).await()

                // Merekam aktivitas "memberi ulasan"
                val aktivitas = Aktivitas(
                    teks = "Memberi ulasan di $tempatNama",
                    tipe = "ulasan"
                )
                db.collection("users").document(currentUser.uid).collection("aktivitas").add(aktivitas).await()


                // Muat ulang data ulasan untuk menampilkan ulasan baru
                val ulasanSnapshot = db.collection("tempat").document(tempatId).collection("ulasan").get().await()
                val ulasanList = ulasanSnapshot.toObjects(Ulasan::class.java).mapIndexed { index, ulasanBaru ->
                    ulasanBaru.copy(id = ulasanSnapshot.documents[index].id)
                }
                _uiState.update { it.copy(ulasanList = ulasanList) }

            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isSubmittingUlasan = false) }
            }
        }
    }
}