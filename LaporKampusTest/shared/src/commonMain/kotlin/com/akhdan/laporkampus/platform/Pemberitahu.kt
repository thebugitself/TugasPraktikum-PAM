package com.akhdan.laporkampus.platform

/** Notifikasi lokal. Implementasi per platform diberikan dari titik masuk (Context lewat constructor). */
interface Pemberitahu {
    fun tampilkan(judul: String, isi: String)
}

/** Versi palsu untuk pengujian: hanya mencatat pesan ke list. */
class PemberitahuPalsu : Pemberitahu {
    val pesan = mutableListOf<Pair<String, String>>()
    override fun tampilkan(judul: String, isi: String) { pesan += judul to isi }
}
