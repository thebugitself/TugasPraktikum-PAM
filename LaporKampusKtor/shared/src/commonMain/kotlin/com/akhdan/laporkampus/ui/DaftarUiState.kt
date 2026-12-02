package com.akhdan.laporkampus.ui

import com.akhdan.laporkampus.data.Laporan

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val laporan: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
