package com.akhdan.laporkampus.ui

import com.akhdan.laporkampus.data.SumberUji
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FormLaporanViewModelTest {
    private val sumber = SumberUji()

    @BeforeTest fun mulai() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun selesai() = Dispatchers.resetMain()

    @Test
    fun kirimBerhasilMengosongkanFormDanMenyimpanLaporan() = runTest {
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1 R201")
        vm.kirim()
        advanceUntilIdle()
        assertEquals(1, sumber.terkirim.size)
        assertEquals("", vm.uiState.value.judul)
        assertTrue(vm.uiState.value.terkirim)
    }

    @Test
    fun kirimGagalTidakMenghapusIsian() = runTest {
        sumber.gagal = true
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1 R201")
        vm.kirim()
        advanceUntilIdle()
        assertEquals("AC mati", vm.uiState.value.judul)
        assertNotNull(vm.uiState.value.pesan)
        assertFalse(vm.uiState.value.terkirim)   // gagal TIDAK boleh memicu kembali ke daftar
    }

    @Test
    fun formKosongTidakMengirimApaPun() = runTest {
        val vm = FormLaporanViewModel(sumber)
        vm.kirim()
        advanceUntilIdle()
        assertEquals(0, sumber.terkirim.size)
    }

    @Test
    fun kategoriDanUrgensiIkutTerkirim() = runTest {
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC netes"); vm.ubahLokasi("GKU 1")
        vm.ubahKategori("AC"); vm.ubahUrgensi("Tinggi")
        vm.kirim()
        advanceUntilIdle()
        assertEquals("AC", sumber.terkirim.single().kategori)
        assertEquals("Tinggi", sumber.terkirim.single().urgensi)
    }

    @Test
    fun saranAiDipakaiHanyaMengisiFormTanpaMengirim() = runTest {
        val awal = IsianAwal("AC netes", "AC", "GKU 1", "Tinggi")
        val vm = FormLaporanViewModel(sumber, awal)
        advanceUntilIdle()
        assertEquals("GKU 1", vm.uiState.value.lokasi)
        assertTrue(vm.uiState.value.dariAi)
        assertEquals(0, sumber.terkirim.size)    // tidak tersimpan otomatis
        assertNull(vm.uiState.value.idBaru)
    }
}
