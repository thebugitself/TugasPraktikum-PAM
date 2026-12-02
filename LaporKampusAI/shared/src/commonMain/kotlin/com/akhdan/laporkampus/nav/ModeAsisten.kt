package com.akhdan.laporkampus.nav

/** Pilihan asisten dari tab Profil. Penggantiannya hanya satu baris di App.kt. */
enum class ModeAsisten(val label: String) {
    OTOMATIS("Otomatis: Gemini bila kunci ada, demo bila kosong"),
    PALSU("Demo: AsistenPalsu (tanpa kuota)"),
    KUNCI_SALAH("Uji gagal: Gemini dengan kunci salah"),
}
