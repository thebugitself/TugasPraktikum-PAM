package com.akhdan.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.Sumber
import com.akhdan.laporkampus.data.pesanUntuk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormUiState(
    val judul: String = "",
    val lokasi: String = "",
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
    val idBaru: Int? = null,
) {
    val bisaKirim get() = judul.isNotBlank() && lokasi.isNotBlank() && !sedangMengirim
    val terkirim get() = idBaru != null
}

class FormLaporanViewModel(private val sumber: Sumber<Laporan>) : ViewModel() {
    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    fun ubahJudul(v: String) = _uiState.update { it.copy(judul = v, pesan = null) }
    fun ubahLokasi(v: String) = _uiState.update { it.copy(lokasi = v, pesan = null) }

    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return
        viewModelScope.launch {
            _uiState.value = s.copy(sedangMengirim = true, pesan = null)
            _uiState.value = try {
                val tersimpan = sumber.kirim(Laporan(0, s.judul.trim(), s.lokasi.trim()))
                FormUiState(pesan = "Laporan terkirim", idBaru = tersimpan.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Isi form tidak dikosongkan: pengguna cukup menekan Kirim lagi.
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e))
            }
        }
    }
}
