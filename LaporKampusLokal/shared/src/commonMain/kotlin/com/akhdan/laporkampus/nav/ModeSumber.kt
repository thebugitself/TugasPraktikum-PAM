package com.akhdan.laporkampus.nav

/** Pilihan jaringan untuk menguji offline-first dari tab Profil. Database tetap sama di semua mode. */
enum class ModeSumber(val label: String) {
    JARINGAN("Online: server sungguhan"),
    SALAH_ALAMAT("Offline: alamat server salah (simulasi mode pesawat)"),
    SERVER_500("Server error 500"),
}
