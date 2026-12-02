package com.akhdan.laporkampus.data

sealed class StatusLaporan {
    data object Baru : StatusLaporan()
    data class Diproses(val petugas: String) : StatusLaporan()
    data class Selesai(val catatan: String) : StatusLaporan()
}

fun StatusLaporan.label(): String = when (this) {
    StatusLaporan.Baru -> "Dikirim, menunggu ditinjau"
    is StatusLaporan.Diproses -> "Sedang diproses${if (petugas.isBlank()) "" else " oleh $petugas"}"
    is StatusLaporan.Selesai -> "Selesai ditangani${if (catatan.isBlank()) "" else ": $catatan"}"
}

data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val kategori: String = "",
    val urgensi: String = "",
    val fotoUrl: String? = null,
    /** Foto bukti (JPEG), diambil lewat kamera. Opsional: laporan tetap sah tanpa foto. */
    val foto: ByteArray? = null,
    val status: StatusLaporan = StatusLaporan.Baru,
)
