package com.akhdan.laporkampus.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Sumber data palsu di memori. Minggu depan diganti sumber dari server (Ktor). */
object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(
        listOf(
            Laporan(1, "AC kelas mati", "Gedung E, E201", "AC tidak menyala sejak pagi."),
            Laporan(2, "Proyektor buram", "Gedung F, F303", "Gambar proyektor tidak fokus.", StatusLaporan.DIPROSES),
            Laporan(3, "Lampu koridor padam", "Gedung C lantai 2", "Tiga lampu koridor mati."),
            Laporan(4, "Wastafel bocor", "Toilet Labtek 1", "Air menetes terus dari pipa.", StatusLaporan.SELESAI),
            Laporan(5, "Kursi patah", "Gedung D, D105", "Dua kursi kaki patah."),
            Laporan(6, "Wi-Fi lemot", "Perpustakaan", "Wi-Fi kampus putus-putus."),
            Laporan(7, "Stop kontak rusak", "Gedung E, E305", "Stop kontak di dekat jendela tidak ada listrik."),
            Laporan(8, "Papan tulis kotor", "Gedung F, F101", "Bekas spidol permanen tidak bisa dihapus."),
            Laporan(9, "Pintu macet", "Labtek 3", "Pintu lab susah dibuka.", StatusLaporan.DIPROSES),
            Laporan(10, "Sampah menumpuk", "Kantin utama", "Tempat sampah penuh sejak kemarin."),
        )
    )
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    /** Menambah laporan baru, mengembalikan id-nya. */
    fun tambah(judul: String, lokasi: String, deskripsi: String): Int {
        var idBaru = 0
        _daftar.update { lama ->
            idBaru = (lama.maxOfOrNull { it.id } ?: 0) + 1
            listOf(Laporan(idBaru, judul, lokasi, deskripsi)) + lama
        }
        return idBaru
    }

    fun ubahStatus(id: Int, status: StatusLaporan) {
        _daftar.update { lama -> lama.map { if (it.id == id) it.copy(status = status) else it } }
    }
}
