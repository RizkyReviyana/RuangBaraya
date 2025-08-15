package id.ruangbaraya.publicspace.main.peta

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import id.ruangbaraya.publicspace.main.jelajahi.model.Tempat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PetaUiState(
    val isLoading: Boolean = true,
    val tempatList: List<Tempat> = emptyList(),
    val error: String? = null
)

class PetaViewModel : ViewModel() {

    private val db = Firebase.firestore
    private val _uiState = MutableStateFlow(PetaUiState())
    val uiState = _uiState.asStateFlow()

    init {
        listenToTempatList()
    }

    private fun listenToTempatList() {
        _uiState.value = PetaUiState(isLoading = true)
        db.collection("tempat")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _uiState.value = PetaUiState(isLoading = false, error = error.message)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val tempatList = snapshot.toObjects(Tempat::class.java).mapIndexed { index, tempat ->
                        tempat.copy(id = snapshot.documents[index].id)
                    }
                    _uiState.value = PetaUiState(isLoading = false, tempatList = tempatList)
                }
            }
    }
}
