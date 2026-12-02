package com.akhdan.laporkampus.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Bentuk data PERSIS seperti dikirim server (JSONPlaceholder /todos):
 *   { "userId": 1, "id": 7, "title": "...", "completed": false }
 */
@Serializable
data class LaporanDto(
    val id: Int,
    @SerialName("title") val judul: String,
    @SerialName("userId") val pelapor: Int = 0,
    @SerialName("completed") val selesai: Boolean = false,
    val lokasi: String? = null,
    val petugas: String? = null,
    val catatan: String? = null,
)

@Serializable
data class LaporanBaruDto(
    @SerialName("title") val judul: String,
    val lokasi: String,
    @SerialName("userId") val pelapor: Int = 1,
    @SerialName("completed") val selesai: Boolean = false,
)

private fun gedung(pelapor: Int) = "Gedung ${'A' + ((pelapor - 1).coerceAtLeast(0) % 10)}"

/** Status di server berupa teks. Tabel lokal menyimpannya apa adanya, seperti LaporanDto. */
fun LaporanDto.statusTeks(): String = when {
    selesai -> "Selesai"
    id % 3 == 0 -> "Diproses"
    else -> "Baru"
}

fun LaporanDto.lokasiTeks(): String = lokasi ?: gedung(pelapor)
fun LaporanDto.petugasTeks(): String? = if (statusTeks() == "Diproses") (petugas ?: "Petugas gedung") else petugas
fun LaporanDto.judulRapi(): String = judul.replaceFirstChar { it.uppercase() }

fun statusDariTeks(status: String, petugas: String?): StatusLaporan = when (status) {
    "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
    "Selesai" -> StatusLaporan.Selesai("")
    else -> StatusLaporan.Baru
}
