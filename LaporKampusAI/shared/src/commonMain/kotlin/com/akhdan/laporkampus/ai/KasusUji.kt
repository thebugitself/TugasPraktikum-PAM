package com.akhdan.laporkampus.ai

/**
 * Sepuluh kasus uji. Kolom "benar" DITULIS MANUSIA SEBELUM melihat jawaban AI,
 * supaya kunci jawaban tidak ikut menyesuaikan diri. Ada yang mudah, yang ambigu
 * (nomor 4 dan 5), dan yang tidak menyebut gedung (4, 7, 10).
 */
data class KasusUji(val deskripsi: String, val kategori: String, val gedung: String, val urgensi: String)

val KASUS_UJI = listOf(
    KasusUji("AC di GKU 1 R201 netes ke meja, lantai licin", "AC", "GKU 1", "Tinggi"),
    KasusUji("Lampu koridor Labtek 3 berkedip", "Listrik", "Labtek 3", "Rendah"),
    KasusUji("Stopkontak R305 GKU 2 gosong", "Listrik", "GKU 2", "Tinggi"),
    KasusUji("Air hujan masuk lewat plafon", "Bangunan", "Tidak disebut", "Sedang"),
    KasusUji("Proyektor tidak menyala di Labtek 1", "Elektronik kelas", "Labtek 1", "Sedang"),
    KasusUji("Kursi patah di lantai 2 Perpustakaan", "Perabot", "Perpustakaan", "Sedang"),
    KasusUji("Keran wastafel bocor", "Air", "Tidak disebut", "Sedang"),
    KasusUji("Pintu R305 GKU 2 macet", "Bangunan", "GKU 2", "Rendah"),
    KasusUji("AC tidak dingin di Labtek 3", "AC", "Labtek 3", "Rendah"),
    KasusUji("Meja dosen goyang", "Perabot", "Tidak disebut", "Rendah"),
)

data class HasilEvaluasi(
    val selesai: Int = 0,
    val total: Int = KASUS_UJI.size,
    val cocokKategori: Int = 0,
    val cocokGedung: Int = 0,
    val cocokUrgensi: Int = 0,
    val gagal: Int = 0,
    val salah: List<String> = emptyList(),
) {
    val selesaiSemua get() = selesai == total
    fun persen(n: Int) = if (selesai == 0) 0 else n * 100 / selesai
}
