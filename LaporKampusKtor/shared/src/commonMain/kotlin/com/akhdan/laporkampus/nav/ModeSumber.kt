package com.akhdan.laporkampus.nav

/** Pilihan sumber data untuk menguji ketiga keadaan layar dari tab Profil. */
enum class ModeSumber(val label: String) {
    JARINGAN("Server sungguhan (jsonplaceholder)"),
    PALSU("Sumber palsu di memori"),
    SALAH_ALAMAT("Alamat server salah (simulasi internet mati)"),
    SERVER_500("Server error 500"),
    LAMBAT("Server lambat 5 detik (lihat Memuat)"),
    TIMEOUT("Server menjawab 10 detik (timeout 10 detik)"),
}
