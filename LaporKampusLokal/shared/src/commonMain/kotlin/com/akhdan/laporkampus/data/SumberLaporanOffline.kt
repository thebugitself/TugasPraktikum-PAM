package com.akhdan.laporkampus.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.akhdan.laporkampus.db.LaporKampusDb
import com.akhdan.laporkampus.db.LaporanEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

fun LaporanEntity.keLaporan() = Laporan(
    id = id.toInt(),
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = statusDariTeks(status, petugas),
)

/**
 * Offline-first: layar membaca dari database, jaringan hanya menyegarkan isinya.
 * Mengimplementasikan Sumber<Laporan> juga, jadi form tetap memakai sumber.kirim.
 */
class SumberLaporanOffline(
    private val db: LaporKampusDb,
    private val api: LaporanApi,
) : Sumber<Laporan> {
    private val q = db.laporanQueries

    fun pantauSemua(): Flow<List<Laporan>> =
        q.semua().asFlow().mapToList(Dispatchers.Default).map { daftar -> daftar.map { it.keLaporan() } }

    fun pantauSatu(id: Int): Flow<Laporan?> =
        q.byId(id.toLong()).asFlow().mapToOneOrNull(Dispatchers.Default).map { it?.keLaporan() }

    fun adaLokal(id: Int): Boolean = q.byId(id.toLong()).executeAsOneOrNull() != null

    /** Ambil dari server DULU, baru tulis ke database. Kalau server gagal, data lama aman. */
    suspend fun segarkan() {
        val dariServer = api.semua() // bisa gagal
        db.transaction {
            q.hapusDariServer()
            dariServer.forEach {
                q.simpan(it.id.toLong(), it.judulRapi(), it.lokasiTeks(), it.statusTeks(), it.petugasTeks())
            }
        }
    }

    /** Satu laporan yang belum ada di database (misalnya dibuka dari tautan). */
    suspend fun muatSatu(id: Int) {
        val dto = api.ambil(id)
        q.simpan(dto.id.toLong(), dto.judulRapi(), dto.lokasiTeks(), dto.statusTeks(), dto.petugasTeks())
    }

    override suspend fun semua(): List<Laporan> = pantauSemua().first()

    override suspend fun ambil(id: Int): Laporan =
        q.byId(id.toLong()).executeAsOneOrNull()?.keLaporan() ?: muatSatu(id).let { ambil(id) }

    override fun pantau(id: Int): Flow<Laporan> = pantauSatu(id).filterNotNull()

    /** POST ke server, lalu hasilnya ditulis ke database supaya daftar ikut berubah lewat Flow. */
    override suspend fun kirim(baru: Laporan): Laporan {
        val dto = api.kirim(LaporanBaruDto(baru.judul, baru.lokasi))
        // JSONPlaceholder selalu menjawab id 201 dan tidak menyimpannya: beri id unik mulai 1000.
        val id = q.idTerbesarLokal().executeAsOne() + 1
        q.simpan(id, dto.judul, baru.lokasi, "Baru", null)
        return q.byId(id).executeAsOne().keLaporan()
    }
}
