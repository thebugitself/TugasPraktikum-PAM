package com.akhdan.laporkampus.ai

import com.akhdan.laporkampus.data.pesanUntuk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class JudulDanPesanTest {
    @Test
    fun judulPendekTidakDipotong() = assertEquals("AC mati", judulDariDeskripsi("  AC mati  "))

    @Test
    fun judulLebihDari40KarakterDipotong() {
        val hasil = judulDariDeskripsi("AC di GKU 1 R201 netes terus ke meja dosen sampai lantainya licin sekali")
        assertTrue(hasil.endsWith("..."))
        assertTrue(hasil.length <= 43)
    }

    @Test
    fun spasiBerlebihDirapikan() = assertEquals("AC mati di R201", judulDariDeskripsi("AC   mati\n di  R201"))

    @Test
    fun idTidakAdaDiterjemahkanKePesanRamah() =
        assertEquals("Laporan tidak ditemukan.", pesanUntuk(NoSuchElementException()))

    @Test
    fun errorTidakDikenalMenjadiPesanInternet() =
        assertEquals("Tidak bisa terhubung. Periksa internet.", pesanUntuk(IllegalStateException("x")))
}
