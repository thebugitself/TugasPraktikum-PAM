package com.akhdan.laporkampus.data

import com.akhdan.laporkampus.ai.AsistenLaporan
import com.akhdan.laporkampus.ai.SaranLaporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Fake: cepat (tanpa jaringan dan delay), bisa diatur (gagal = true), bisa diperiksa (terkirim).
 * Dipakai sebagai pengganti server sungguhan di semua test.
 */
class SumberUji(awal: List<Laporan> = emptyList()) : Sumber<Laporan> {
    val terkirim = mutableListOf<Laporan>().apply { addAll(awal) }
    var gagal = false

    override suspend fun semua(): List<Laporan> {
        if (gagal) error("internet kampus mati")
        return terkirim.toList()
    }
    override suspend fun ambil(id: Int): Laporan {
        if (gagal) error("internet kampus mati")
        return terkirim.first { it.id == id }
    }
    override fun pantau(id: Int): Flow<Laporan> = flowOf(terkirim.first { it.id == id })
    override suspend fun kirim(baru: Laporan): Laporan {
        if (gagal) error("internet kampus mati")
        val hasil = baru.copy(id = terkirim.size + 1)
        terkirim += hasil
        return hasil
    }
}

class AsistenGagal : AsistenLaporan {
    override suspend fun sarankan(isi: String) =
        Result.failure<SaranLaporan>(IllegalStateException("kuota habis"))
}

/** Asisten yang menjawab sesuai kunci jawaban, atau selalu salah bila [benar] = false. */
class AsistenKunci(private val benar: Boolean = true) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        val kasus = com.akhdan.laporkampus.ai.KASUS_UJI.first { it.deskripsi == isi }
        return Result.success(
            if (benar) SaranLaporan(kasus.kategori, kasus.gedung, kasus.urgensi)
            else SaranLaporan("Air", "Tidak disebut", "Rendah".takeIf { kasus.urgensi != "Rendah" } ?: "Tinggi")
        )
    }
}
