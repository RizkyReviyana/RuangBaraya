package id.ruangbaraya.publicspace.navigation

sealed class Screen(val route: String) {
    // Rute utama di Bottom Navigation
    object Jelajahi : Screen("jelajahi")
    object Peta : Screen("peta")
    object Acara : Screen("acara")
    object Profil : Screen("profil")

    // Rute untuk sub-halaman dari Profil
    object Pengaturan : Screen("pengaturan")
    object EditProfil : Screen("edit_profil")
    object UbahPassword : Screen("ubah_password")
    object Bantuan : Screen("bantuan")
    object Tentang : Screen("tentang")

    // Rute untuk halaman detail dengan argumen
    object DetailTempat : Screen("detail_tempat/{tempatId}") {
        fun createRoute(tempatId: String) = "detail_tempat/$tempatId"
    }
    object DetailAcara : Screen("detail_acara/{acaraId}") {
        fun createRoute(acaraId: String) = "detail_acara/$acaraId"
    }
    object GaleriFoto : Screen("galeri_foto/{tempatId}") {
        fun createRoute(tempatId: String) = "galeri_foto/$tempatId"
    }
}