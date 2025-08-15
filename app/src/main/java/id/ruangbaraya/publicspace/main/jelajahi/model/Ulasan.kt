package id.ruangbaraya.publicspace.main.detail.model

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Ulasan(
    val id: String = "",
    val idPengguna: String = "",
    val namaPengguna: String = "Anonim", // Default name
    val rating: Int = 0,
    val teksUlasan: String = "",
    val urlFotoUlasan: String? = null, // Foto bersifat opsional
    @ServerTimestamp
    val createdAt: Date? = null // Firebase akan mengisi ini secara otomatis
)