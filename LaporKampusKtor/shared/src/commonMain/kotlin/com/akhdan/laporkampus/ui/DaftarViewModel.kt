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
import kotlinx.coroutines.launch

class DaftarViewModel(private val sumber: Sumber<Laporan>) : ViewModel() {
    private val _uiState = MutableStateFlow<DaftarUiState>(DaftarUiState.Memuat)
    val uiState: StateFlow<DaftarUiState> = _uiState.asStateFlow()

    init { muat() }

    fun muat() {
        viewModelScope.launch {
            _uiState.value = DaftarUiState.Memuat
            _uiState.value = try {
                DaftarUiState.Berhasil(sumber.semua())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DaftarUiState.Gagal(pesanUntuk(e))
            }
        }
    }

    /**
     * Muat ulang tanpa kembali ke Memuat: dipanggil saat layar aktif lagi (misalnya
     * setelah mengirim laporan). Kalau gagal, daftar lama dibiarkan tampil.
     */
    fun segarkan() {
        if (_uiState.value !is DaftarUiState.Berhasil) return
        viewModelScope.launch {
            try {
                _uiState.value = DaftarUiState.Berhasil(sumber.semua())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
}
