package id.ruangbaraya.publicspace.main.jelajahi

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import id.ruangbaraya.publicspace.core.location.LocationService
import id.ruangbaraya.publicspace.main.jelajahi.model.Tempat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class JelajahiUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedCategory: String = "Semua",
    val allTempatList: List<Tempat> = emptyList(),
    val filteredTempatList: List<Tempat> = emptyList(),
    val error: String? = null
)

class JelajahiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Firebase.firestore
    private val locationService = LocationService(application.applicationContext)

    private val _uiState = MutableStateFlow(JelajahiUiState())
    val uiState = _uiState.asStateFlow()

    fun onPermissionResult(isGranted: Boolean) {
        if (isGranted) {
            fetchUserLocationAndThenTempatList()
        } else {
            listenToTempatList(null)
        }
    }

    private fun fetchUserLocationAndThenTempatList() {
        viewModelScope.launch {
            val userLocation = locationService.getLastKnownLocation()
            listenToTempatList(userLocation)
        }
    }

    private fun listenToTempatList(userLocation: Location?) {
        _uiState.update { it.copy(isLoading = true) }
        db.collection("tempat")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val tempatList = snapshot.toObjects(Tempat::class.java).mapIndexed { index, tempat ->
                        val id = snapshot.documents[index].id
                        var jarak: Double? = null
                        var estimasi: Int? = null

                        if (userLocation != null && tempat.lokasi != null) {
                            val results = FloatArray(1)
                            Location.distanceBetween(
                                userLocation.latitude, userLocation.longitude,
                                tempat.lokasi.latitude, tempat.lokasi.longitude,
                                results
                            )
                            jarak = (results[0] / 1000.0)
                            estimasi = (jarak * 14).roundToInt()
                        }

                        tempat.copy(
                            id = id,
                            jarakKm = jarak,
                            estimasiJalanKakiMenit = estimasi
                        )
                    }
                    _uiState.update { it.copy(isLoading = false, allTempatList = tempatList) }
                    applyFilters()
                }
            }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        applyFilters()
    }

    private fun applyFilters() {
        val currentState = _uiState.value
        val filteredList = currentState.allTempatList
            .filter { tempat ->
                val matchesSearch = tempat.nama.contains(currentState.searchQuery, ignoreCase = true)
                val matchesCategory = currentState.selectedCategory == "Semua" || tempat.kategori == currentState.selectedCategory
                matchesSearch && matchesCategory
            }
            .sortedBy { it.jarakKm }

        _uiState.update { it.copy(filteredTempatList = filteredList) }
    }
}