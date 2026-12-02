package com.akhdan.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.SumberLaporanOffline
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DaftarViewModel(private val sumber: SumberLaporanOffline) : ViewModel() {
    /** Selalu dari database. */
    val laporan: StateFlow<List<Laporan>> = sumber.pantauSemua()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Hanya hasil segarkan: null kalau berhasil. Gagal turun pangkat jadi pesan kecil. */
    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _menyegarkan = MutableStateFlow(false)
    val menyegarkan: StateFlow<Boolean> = _menyegarkan.asStateFlow()

    init { segarkan() }

    fun segarkan() {
        viewModelScope.launch {
            _menyegarkan.value = true
            _pesan.value = try {
                sumber.segarkan()
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "Offline. Menampilkan data terakhir."
            }
            _menyegarkan.value = false
        }
    }
}
