package id.ruangbaraya.publicspace.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

class LocationService(context: Context) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getLastKnownLocation(): Location? {
        // Fungsi ini hanya akan dipanggil setelah izin diberikan,
        // sehingga @SuppressLint aman digunakan di sini.
        return try {
            fusedLocationClient.lastLocation.await()
        } catch (e: Exception) {
            // Gagal mendapatkan lokasi, bisa jadi karena GPS mati atau masalah lain
            null
        }
    }
}