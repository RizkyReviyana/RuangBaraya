package id.ruangbaraya.publicspace.main.acara

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.Firebase
import id.ruangbaraya.publicspace.main.acara.model.Acara
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.*

// Enum untuk filter rentang waktu dikembalikan
enum class TimeFilter {
    MINGGU_INI,
    BULAN_INI
}

data class AcaraUiState(
    val isLoading: Boolean = true,
    val acaraList: List<Acara> = emptyList(),
    val error: String? = null,
    // Mengembalikan state untuk filter waktu
    val selectedTimeFilter: TimeFilter = TimeFilter.MINGGU_INI
)

class AcaraViewModel : ViewModel() {

    private val db = Firebase.firestore
    private val _uiState = MutableStateFlow(AcaraUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Memuat data berdasarkan filter default
        fetchAcara()
    }

    // Fungsi untuk mengubah filter dari UI
    fun setTimeFilter(filter: TimeFilter) {
        _uiState.update { it.copy(selectedTimeFilter = filter) }
        fetchAcara()
    }

    // Fungsi fetchAcara dikembalikan seperti semula
    private fun fetchAcara() {
        _uiState.update { it.copy(isLoading = true, error = null) }

        var query: Query = db.collection("acara")

        val calendar = Calendar.getInstance()
        val now = calendar.time

        when (_uiState.value.selectedTimeFilter) {
            TimeFilter.MINGGU_INI -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.add(Calendar.WEEK_OF_YEAR, 1)
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                val endOfWeek = calendar.time
                query = query.whereGreaterThanOrEqualTo("waktuMulai", now)
                    .whereLessThanOrEqualTo("waktuMulai", endOfWeek)
            }
            TimeFilter.BULAN_INI -> {
                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                val endOfMonth = calendar.time
                query = query.whereGreaterThanOrEqualTo("waktuMulai", now)
                    .whereLessThanOrEqualTo("waktuMulai", endOfMonth)
            }
        }

        query.orderBy("waktuMulai", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val acaraList = snapshot.toObjects(Acara::class.java).mapIndexed { index, acara ->
                        acara.copy(id = snapshot.documents[index].id)
                    }
                    _uiState.update { it.copy(isLoading = false, acaraList = acaraList) }
                }
            }
    }
}