package com.akhdan.laporkampus.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormUiStateTest {
    @Test
    fun formKosongTidakBisaDikirim() {
        val state = FormUiState()            // Arrange
        val hasil = state.bisaKirim          // Act
        assertFalse(hasil)                   // Assert
    }

    @Test
    fun judulHanyaSpasiTidakBisaDikirim() {
        // Tes ini menjaga bug lama: isNotEmpty() meloloskan judul tiga spasi.
        assertFalse(FormUiState(judul = "   ", lokasi = "GKU 1 R201").bisaKirim)
    }

    @Test
    fun lokasiHanyaSpasiTidakBisaDikirim() {
        assertFalse(FormUiState(judul = "AC mati", lokasi = "  ").bisaKirim)
    }

    @Test
    fun judulDanLokasiTerisiBisaDikirim() {
        assertTrue(FormUiState(judul = "AC mati", lokasi = "GKU 1 R201").bisaKirim)
    }

    @Test
    fun sedangMengirimTidakBisaDikirimLagi() {
        assertFalse(FormUiState(judul = "AC mati", lokasi = "GKU 1 R201", sedangMengirim = true).bisaKirim)
    }

    @Test
    fun terkirimHanyaBilaIdBaruAda() {
        assertFalse(FormUiState().terkirim)
        assertTrue(FormUiState(idBaru = 3).terkirim)
    }
}
