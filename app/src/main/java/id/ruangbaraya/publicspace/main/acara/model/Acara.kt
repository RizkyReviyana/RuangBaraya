// id.ruangbaraya.publicspace.main.acara.model.Acara.kt

package id.ruangbaraya.publicspace.main.acara.model

import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Acara(
    val id: String = "",
    val nama: String = "",
    val namaTempat: String = "",
    val deskripsi: String = "",
    val penyelenggara: String = "", // Tambahkan penyelenggara
    val urlGambar: String = "", // PERUBAHAN: Tambahkan field untuk URL gambar
    val lokasi: GeoPoint? = null, // Tambahkan lokasi untuk tombol peta
    @ServerTimestamp
    val waktuMulai: Date? = null,
    @ServerTimestamp
    val waktuSelesai: Date? = null
)