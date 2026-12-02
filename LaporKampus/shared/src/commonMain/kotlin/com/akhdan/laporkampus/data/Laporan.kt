package com.akhdan.laporkampus.data

enum class StatusLaporan { DIKIRIM, DIPROSES, SELESAI }

fun StatusLaporan.label(): String = when (this) {
    StatusLaporan.DIKIRIM -> "Dikirim, menunggu ditinjau"
    StatusLaporan.DIPROSES -> "Sedang diproses petugas"
    StatusLaporan.SELESAI -> "Selesai ditangani"
}

data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val deskripsi: String,
    val status: StatusLaporan = StatusLaporan.DIKIRIM,
)
