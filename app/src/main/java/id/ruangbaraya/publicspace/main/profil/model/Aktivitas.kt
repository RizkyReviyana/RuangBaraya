// id/ruangbaraya/publicspace/main/profil/model/Aktivitas.kt

package id.ruangbaraya.publicspace.main.profil.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Aktivitas(
    val id: String = "",
    val teks: String = "", // Contoh: "Memberi ulasan di Taman Lansia"
    val tipe: String = "", // Contoh: "ulasan", "favorit"
    @ServerTimestamp
    val createdAt: Date? = null
)