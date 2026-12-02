package com.akhdan.laporkampus.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

/**
 * Sumber dari server. Server latihan (JSONPlaceholder) menjawab POST dengan 201
 * tetapi TIDAK menyimpannya, jadi laporan yang baru dikirim kita ingat di
 * [terkirim] supaya muncul di daftar dan bisa dibuka detailnya.
 */
class SumberLaporanJaringan(private val api: LaporanApi) : Sumber<Laporan> {
    private val terkirim = MutableStateFlow<List<Laporan>>(emptyList())

    override suspend fun semua(): List<Laporan> =
        terkirim.value.reversed() + api.semua().map { it.keLaporan() }

    override suspend fun ambil(id: Int): Laporan =
        terkirim.value.firstOrNull { it.id == id } ?: api.ambil(id).keLaporan()

    override fun pantau(id: Int): Flow<Laporan> = flow { emit(ambil(id)) }

    override suspend fun kirim(baru: Laporan): Laporan {
        val dto = api.kirim(LaporanBaruDto(baru.judul, baru.lokasi))
        // JSONPlaceholder selalu menjawab id 201; buat unik per laporan terkirim.
        val laporan = Laporan(
            id = 1000 + terkirim.value.size,
            judul = dto.judul,
            lokasi = baru.lokasi,
            kategori = baru.kategori,
            urgensi = baru.urgensi,
            status = StatusLaporan.Baru,
            foto = baru.foto, // server latihan tidak menyimpan foto, jadi diingat di sini
        )
        terkirim.update { it + laporan }
        return laporan
    }
}
