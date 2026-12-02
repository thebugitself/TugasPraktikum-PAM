package com.akhdan.laporkampus.data

import com.akhdan.laporkampus.db.PreferensiQueries

/** Nilai kecil berkunci tunggal. Pola: baca nilai lama, hitung yang baru, tulis lagi. */
class Preferensi(private val q: PreferensiQueries) {
    fun ambil(kunci: String): String? = q.ambil(kunci).executeAsOneOrNull()
    fun simpan(kunci: String, nilai: String) = q.simpan(kunci, nilai)

    /** Latihan 1: jumlah aplikasi dibuka, tetap berlanjut setelah aplikasi ditutup. */
    fun hitungBuka(): Int {
        val baru = (ambil("jumlah_dibuka")?.toIntOrNull() ?: 0) + 1
        simpan("jumlah_dibuka", baru.toString())
        return baru
    }
}
