package com.akhdan.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhdan.laporkampus.ai.AsistenLaporan
import com.akhdan.laporkampus.ai.HasilEvaluasi
import com.akhdan.laporkampus.ai.KASUS_UJI
import com.akhdan.laporkampus.ai.kuotaHabis
import com.akhdan.laporkampus.ai.sensorKunci
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel hanya tahu AsistenLaporan. Ia tidak tahu ada Gemini, Ktor, atau kunci API. */
class AsistenViewModel(private val asisten: AsistenLaporan) : ViewModel() {
    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui: StateFlow<AsistenUiState> = _ui.asStateFlow()

    private val _evaluasi = MutableStateFlow<HasilEvaluasi?>(null)
    val evaluasi: StateFlow<HasilEvaluasi?> = _evaluasi.asStateFlow()
    private var sedangEvaluasi = false

    fun minta(deskripsi: String) {
        // Mencegah satu laporan memakai kuota dua kali saat tombol ditekan berulang.
        if (_ui.value == AsistenUiState.Memuat || deskripsi.isBlank()) return
        viewModelScope.launch {
            _ui.value = AsistenUiState.Memuat
            _ui.value = asisten.sarankan(deskripsi).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = {
                    // Detail untuk developer ke log, pesan pendek untuk pengguna.
                    println("LaporKampus AI gagal: ${it::class.simpleName}: ${sensorKunci(it.message).take(200)}")
                    AsistenUiState.Gagal(
                        if (it.kuotaHabis()) "Kuota AI sedang habis. Coba lagi nanti, atau isi form secara manual."
                        else "Saran AI belum bisa dibuat. Isi form secara manual."
                    )
                },
            )
        }
    }

    fun abaikan() { _ui.value = AsistenUiState.Kosong }

    /** Langkah 10: jalankan 10 kasus uji lewat asisten yang sedang aktif, lalu hitung akurasi. */
    fun jalankanEvaluasi() {
        if (sedangEvaluasi) return
        sedangEvaluasi = true
        viewModelScope.launch {
            try {
                _evaluasi.value = HasilEvaluasi()
                for (kasus in KASUS_UJI) {
                    val hasil = asisten.sarankan(kasus.deskripsi)
                    _evaluasi.update { h ->
                        val e = h ?: HasilEvaluasi()
                        hasil.fold(
                            onSuccess = { s ->
                                val salah = buildList {
                                    if (s.kategori != kasus.kategori) add("kategori: benar ${kasus.kategori}, AI ${s.kategori}")
                                    if (s.gedung != kasus.gedung) add("gedung: benar ${kasus.gedung}, AI ${s.gedung}")
                                    if (s.urgensi != kasus.urgensi) add("urgensi: benar ${kasus.urgensi}, AI ${s.urgensi}")
                                }.map { "${kasus.deskripsi} -> $it" }
                                e.copy(
                                    selesai = e.selesai + 1,
                                    cocokKategori = e.cocokKategori + if (s.kategori == kasus.kategori) 1 else 0,
                                    cocokGedung = e.cocokGedung + if (s.gedung == kasus.gedung) 1 else 0,
                                    cocokUrgensi = e.cocokUrgensi + if (s.urgensi == kasus.urgensi) 1 else 0,
                                    salah = e.salah + salah,
                                )
                            },
                            onFailure = { err ->
                                println("LaporKampus AI evaluasi gagal: ${err::class.simpleName}: ${sensorKunci(err.message).take(160)}")
                                e.copy(selesai = e.selesai + 1, gagal = e.gagal + 1, salah = e.salah + "${kasus.deskripsi} -> panggilan gagal")
                            },
                        )
                    }
                    delay(1500) // jaga kuota per menit
                }
            } finally {
                sedangEvaluasi = false
            }
        }
    }
}
