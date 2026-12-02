package com.akhdan.laporkampus.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Bentuk data PERSIS seperti dikirim server.
 * Server latihan (JSONPlaceholder /todos) mengirim:
 *   { "userId": 1, "id": 7, "title": "...", "completed": false }
 * Nama properti Kotlin dibuat berbahasa laporan lewat @SerialName,
 * jadi kalau server mengganti kunci, cukup file ini yang berubah.
 */
@Serializable
data class LaporanDto(
    val id: Int,
    @SerialName("title") val judul: String,
    @SerialName("userId") val pelapor: Int = 0,
    @SerialName("completed") val selesai: Boolean = false,
    // Kunci opsional: boleh tidak dikirim server (nilai bawaan null).
    val lokasi: String? = null,
    val petugas: String? = null,
    val catatan: String? = null,
)

/** Id dibuat oleh server, jadi tidak ikut dikirim. */
@Serializable
data class LaporanBaruDto(
    @SerialName("title") val judul: String,
    val lokasi: String,
    @SerialName("userId") val pelapor: Int = 1,
    @SerialName("completed") val selesai: Boolean = false,
)

private fun gedung(pelapor: Int) = "Gedung ${'A' + ((pelapor - 1).coerceAtLeast(0) % 10)}"

fun LaporanDto.keLaporan() = Laporan(
    id = id,
    judul = judul.replaceFirstChar { it.uppercase() },
    lokasi = lokasi ?: gedung(pelapor),
    fotoUrl = null,
    status = when {
        selesai -> StatusLaporan.Selesai(catatan.orEmpty())
        id % 3 == 0 -> StatusLaporan.Diproses(petugas ?: "Petugas gedung")
        else -> StatusLaporan.Baru
    }
)
