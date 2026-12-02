package com.akhdan.laporkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.Sumber
import com.akhdan.laporkampus.domain.GEDUNG_KAMPUS
import com.akhdan.laporkampus.domain.gedungTerdekat
import com.akhdan.laporkampus.platform.HasilFoto
import com.akhdan.laporkampus.platform.HasilLokasi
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
    val kategori: String = "",
    val urgensi: String = "",
    val dariAi: Boolean = false,
    val foto: ByteArray? = null,
    val infoFoto: String? = null,
    val izinKameraDitolak: Boolean = false,
    val infoLokasi: String? = null,
    val izinLokasiDitolak: Boolean = false,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
    val idBaru: Int? = null,
) {
    val bisaKirim get() = judul.isNotBlank() && lokasi.isNotBlank() && !sedangMengirim
    val terkirim get() = idBaru != null
}

/** Isian awal dari saran AI yang DIPAKAI pelapor. Tidak pernah terkirim otomatis. */
data class IsianAwal(val judul: String, val kategori: String, val lokasi: String, val urgensi: String)

class FormLaporanViewModel(
    private val sumber: Sumber<Laporan>,
    awal: IsianAwal? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        if (awal == null) FormUiState()
        else FormUiState(judul = awal.judul, lokasi = awal.lokasi, kategori = awal.kategori, urgensi = awal.urgensi, dariAi = true)
    )
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    fun ubahJudul(v: String) = _uiState.update { it.copy(judul = v, pesan = null) }
    fun ubahLokasi(v: String) = _uiState.update { it.copy(lokasi = v, pesan = null) }
    fun ubahKategori(v: String) = _uiState.update { it.copy(kategori = v, pesan = null) }
    fun ubahUrgensi(v: String) = _uiState.update { it.copy(urgensi = v, pesan = null) }

    fun lampirkanFoto(hasil: HasilFoto) = _uiState.update {
        when (hasil) {
            is HasilFoto.Berhasil -> it.copy(foto = hasil.data, infoFoto = null, izinKameraDitolak = false)
            HasilFoto.Dibatalkan -> it.copy(infoFoto = "Foto dibatalkan. Laporan tetap bisa dikirim tanpa foto.")
            HasilFoto.IzinDitolak -> it.copy(
                izinKameraDitolak = true,
                infoFoto = "Tanpa foto, laporan tetap terkirim. Foto membantu petugas melihat kerusakan, " +
                    "tetapi izin kamera dimatikan.",
            )
        }
    }

    fun hapusFoto() = _uiState.update { it.copy(foto = null) }

    fun terapkanLokasi(hasil: HasilLokasi) = _uiState.update {
        when (hasil) {
            is HasilLokasi.Dapat -> {
                val gedung = gedungTerdekat(hasil.posisi, GEDUNG_KAMPUS)
                if (gedung == null) it.copy(infoLokasi = "Gedung tidak ditemukan. Pilih dari daftar.")
                else it.copy(lokasi = gedung, infoLokasi = "Gedung terdekat: $gedung", izinLokasiDitolak = false)
            }
            HasilLokasi.IzinDitolak -> it.copy(
                izinLokasiDitolak = true,
                infoLokasi = "Izin lokasi dimatikan. Pilih gedung dari daftar di bawah.",
            )
            HasilLokasi.TidakTersedia -> it.copy(infoLokasi = "Lokasi belum didapat. Pilih gedung dari daftar di bawah.")
        }
    }

    fun pilihGedung(nama: String) = _uiState.update { it.copy(lokasi = nama, infoLokasi = null) }

    fun kirim() {
        val s = _uiState.value
        if (!s.bisaKirim) return
        viewModelScope.launch {
            _uiState.value = s.copy(sedangMengirim = true, pesan = null)
            _uiState.value = try {
                val tersimpan = sumber.kirim(Laporan(0, s.judul.trim(), s.lokasi.trim(), s.kategori, s.urgensi, foto = s.foto))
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
