// File: main/jelajahi/model/Tempat.kt

package id.ruangbaraya.publicspace.main.jelajahi.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.GeoPoint

// BARU: Data class untuk menyimpan deskripsi dan level aksesibilitas
data class AksesibilitasInfo(
    val deskripsi: String = "",
    val level: String = "ramah" // Contoh: "sangat_ramah", "ramah", "kurang_ramah"
)

data class Tempat(
    val id: String = "",
    val nama: String = "",
    val alamat: String = "",
    val urlGambarUtama: String = "",
    val ratingRataRata: Double = 0.0,
    val jumlahUlasan: Int = 0,
    val lokasi: GeoPoint? = null,
    val deskripsi: String = "",
    val fasilitas: List<String> = emptyList(),
    val kategori: String = "Lainnya",

    // DIPERBARUI: Menggunakan Map untuk menyimpan semua data aksesibilitas
    // Kunci Map bisa berupa "halte", "jalur_pejalan_kaki", "disabilitas", dll.
    val aksesibilitas: Map<String, AksesibilitasInfo> = emptyMap(),

    // Properti yang sudah ada
    @get:Exclude val jarakKm: Double? = null,
    @get:Exclude val estimasiJalanKakiMenit: Int? = null
)