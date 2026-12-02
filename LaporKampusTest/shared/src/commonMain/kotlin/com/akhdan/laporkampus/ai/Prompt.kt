package com.akhdan.laporkampus.ai

/**
 * Prompt disusun oleh kode, bukan pelapor. Empat bagian: peran, konteks, format, contoh.
 * Deskripsi pelapor SELALU di akhir, setelah semua aturan.
 * Versi prompt dicatat di README setiap kali berubah.
 */
const val VERSI_PROMPT = 3

fun susunPrompt(deskripsi: String) = buildString {
    // peran
    appendLine("Kamu membantu admin fasilitas kampus ITERA.")
    // konteks
    appendLine("Gedung: " + GEDUNG.joinToString())
    appendLine("Kategori: " + KATEGORI.joinToString())
    appendLine("Urgensi Tinggi bila membahayakan orang (licin, korsleting, gosong, runtuh).")
    appendLine("Urgensi Sedang bila fasilitas yang dipakai belajar tidak bisa dipakai (proyektor mati, kursi patah, kran bocor).")
    appendLine("Urgensi Rendah bila hanya mengganggu kenyamanan (lampu berkedip, AC kurang dingin, meja goyang).")
    appendLine("Air yang masuk dari atap atau plafon termasuk Bangunan.")
    appendLine("Proyektor, layar, dan perangkat kelas lain termasuk Elektronik kelas.")
    appendLine("Bila gedung tidak disebut, isi gedung dengan Tidak disebut.")
    // format
    appendLine("Jawab hanya dengan JSON sesuai skema.")
    // contoh
    appendLine("Contoh: lampu R305 GKU 2 kedip berarti")
    appendLine("kategori Listrik, gedung GKU 2, urgensi Rendah.")
    append("Deskripsi pelapor: $deskripsi")
}
