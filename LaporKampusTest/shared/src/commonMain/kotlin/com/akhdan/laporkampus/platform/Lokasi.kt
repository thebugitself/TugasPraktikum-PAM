package com.akhdan.laporkampus.platform

import androidx.compose.runtime.Composable

data class Koordinat(val lat: Double, val lon: Double)

sealed interface HasilLokasi {
    data class Dapat(val posisi: Koordinat) : HasilLokasi
    data object IzinDitolak : HasilLokasi
    /** GPS mati, belum dapat sinyal, atau platform tidak punya lokasi (desktop). */
    data object TidakTersedia : HasilLokasi
}

/** Mengembalikan fungsi untuk dipanggil tombol. Izin diminta saat fungsi itu dipanggil. */
@Composable
expect fun rememberAmbilLokasi(hasil: (HasilLokasi) -> Unit): () -> Unit
