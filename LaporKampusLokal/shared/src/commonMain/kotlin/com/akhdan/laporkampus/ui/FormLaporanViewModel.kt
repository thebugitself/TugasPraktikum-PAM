package com.akhdan.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.Sumber
import com.akhdan.laporkampus.data.pesanUntuk
import com.akhdan.laporkampus.db.DrafQueries
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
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

@OptIn(FlowPreview::class)
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan>,
    private val q: DrafQueries,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    init {
        // Draf lama dibaca dan dimasukkan ke form.
        q.ambilDraf().executeAsOneOrNull()?.let { d ->
            _uiState.update { it.copy(judul = d.judul, lokasi = d.lokasi) }
        }
        // Setiap perubahan isi disimpan otomatis, setelah pengguna berhenti mengetik 500 ms.
        viewModelScope.launch {
            _uiState.map { it.judul to it.lokasi }.distinctUntilChanged().debounce(500).collect { (judul, lokasi) ->
                if (judul.isBlank() && lokasi.isBlank()) q.hapusDraf() else q.simpanDraf(judul, lokasi)
            }
        }
    }

    fun ubahJudul(v: String) = _uiState.update { it.copy(judul = v, pesan = null) }
    fun ubahLokasi(v: String) = _uiState.update { it.copy(lokasi = v, pesan = null) }

    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return
        viewModelScope.launch {
            _uiState.value = s.copy(sedangMengirim = true, pesan = null)
            _uiState.value = try {
                val tersimpan = sumber.kirim(Laporan(0, s.judul.trim(), s.lokasi.trim()))
                q.hapusDraf()
                FormUiState(pesan = "Laporan terkirim", idBaru = tersimpan.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Gagal kirim: isi form dan draf tetap tersimpan, pengguna cukup menekan Kirim lagi.
                s.copy(sedangMengirim = false, pesan = "Gagal kirim, draf tetap tersimpan. ${pesanUntuk(e)}")
            }
        }
    }
}
