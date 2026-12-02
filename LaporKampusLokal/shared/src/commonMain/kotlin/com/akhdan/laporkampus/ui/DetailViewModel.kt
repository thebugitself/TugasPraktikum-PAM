package com.akhdan.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.SumberLaporanOffline
import com.akhdan.laporkampus.data.pesanUntuk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Memuat : DetailUiState
    data class Ada(val laporan: Laporan) : DetailUiState
    data class Gagal(val pesan: String) : DetailUiState
}

class DetailViewModel(private val id: Int, private val sumber: SumberLaporanOffline) : ViewModel() {
    private val galat = MutableStateFlow<String?>(null)

    /** Layar membaca database. Server hanya dipanggil kalau laporan belum ada di perangkat. */
    val uiState: StateFlow<DetailUiState> = combine(sumber.pantauSatu(id), galat) { laporan, g ->
        when {
            laporan != null -> DetailUiState.Ada(laporan)
            g != null -> DetailUiState.Gagal(g)
            else -> DetailUiState.Memuat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)

    init { muat() }

    fun muat() {
        viewModelScope.launch {
            galat.value = null
            try {
                if (!sumber.adaLokal(id)) sumber.muatSatu(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                galat.value = pesanUntuk(e)
            }
        }
    }
}
