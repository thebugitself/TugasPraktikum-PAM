package com.akhdan.laporkampus.ai

/** Judul awal form dari teks pelapor sendiri, dipotong supaya tidak terlalu panjang. */
fun judulDariDeskripsi(deskripsi: String, maks: Int = 40): String {
    val bersih = deskripsi.trim().replace(Regex("\\s+"), " ")
    return if (bersih.length <= maks) bersih else bersih.take(maks).trimEnd() + "..."
}
