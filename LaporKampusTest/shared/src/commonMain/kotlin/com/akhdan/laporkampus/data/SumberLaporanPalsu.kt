package com.akhdan.laporkampus.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Sumber palsu di memori, berguna saat server belum siap atau untuk pengujian. */
class SumberLaporanPalsu : Sumber<Laporan> {
    private val daftar = MutableStateFlow(
        listOf(
            Laporan(1, "AC kelas mati", "Gedung E, E201"),
            Laporan(2, "Proyektor buram", "Gedung F, F303", status = StatusLaporan.Diproses("Pak Joko")),
            Laporan(3, "Wastafel bocor", "Toilet Labtek 1", status = StatusLaporan.Selesai("Pipa diganti")),
        )
    )

    override suspend fun semua(): List<Laporan> {
        delay(500)
        return daftar.value
    }
    override suspend fun ambil(id: Int) = daftar.value.first { it.id == id }
    override fun pantau(id: Int) = daftar.map { semua -> semua.first { it.id == id } }
    override suspend fun kirim(baru: Laporan): Laporan {
        val tersimpan = baru.copy(id = daftar.value.size + 1)
        daftar.update { it + tersimpan }
        return tersimpan
    }
}
