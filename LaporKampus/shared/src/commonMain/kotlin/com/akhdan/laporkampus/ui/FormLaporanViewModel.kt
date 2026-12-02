package com.akhdan.laporkampus.ui

import androidx.lifecycle.ViewModel
import com.akhdan.laporkampus.data.PenyimpananLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FormUiState(
    val judul: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
    val error: String? = null,
    val pesan: String? = null,
    val idBaru: Int? = null,
)

class FormLaporanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    fun ubahJudul(v: String) = _uiState.update { it.copy(judul = v, error = null) }
    fun ubahLokasi(v: String) = _uiState.update { it.copy(lokasi = v, error = null) }
    fun ubahDeskripsi(v: String) = _uiState.update { it.copy(deskripsi = v, error = null) }

    fun kirim() {
        val s = _uiState.value
        val error = when {
            s.judul.isBlank() -> "Judul wajib diisi"
            s.lokasi.isBlank() -> "Lokasi wajib diisi"
            s.deskripsi.length < 10 -> "Deskripsi minimal 10 karakter"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        val id = PenyimpananLaporan.tambah(s.judul.trim(), s.lokasi.trim(), s.deskripsi.trim())
        _uiState.update { it.copy(pesan = "Laporan terkirim", idBaru = id) }
    }
}
