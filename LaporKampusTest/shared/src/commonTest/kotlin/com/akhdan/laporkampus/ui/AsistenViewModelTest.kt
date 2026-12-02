package com.akhdan.laporkampus.ui

import com.akhdan.laporkampus.ai.AsistenPalsu
import com.akhdan.laporkampus.ai.KASUS_UJI
import com.akhdan.laporkampus.data.AsistenGagal
import com.akhdan.laporkampus.data.AsistenKunci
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
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {
    @BeforeTest fun mulai() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun selesai() = Dispatchers.resetMain()

    @Test
    fun awalnyaKosong() {
        val vm = AsistenViewModel(AsistenPalsu())
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }

    @Test
    fun asistenBerhasilMenampilkanSaran() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("AC di GKU 1 R201 netes ke meja")
        advanceUntilIdle()   // delay(1000) di AsistenPalsu dilompati waktu virtual
        assertIs<AsistenUiState.Saran>(vm.ui.value)
    }

    @Test
    fun asistenGagalMenampilkanPesanDanTidakCrash() = runTest {
        val vm = AsistenViewModel(AsistenGagal())
        vm.minta("AC di GKU 1 R201 netes ke meja")
        advanceUntilIdle()
        assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }

    @Test
    fun deskripsiKosongTidakMemanggilAsisten() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("   ")
        advanceUntilIdle()
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }

    @Test
    fun abaikanMenutupKartuSaran() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("AC netes")
        advanceUntilIdle()
        vm.abaikan()
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }

    @Test
    fun evaluasiSepuluhKasusMenghitungAkurasi() = runTest {
        val vm = AsistenViewModel(AsistenKunci(benar = true))
        vm.jalankanEvaluasi()
        advanceUntilIdle()
        val h = vm.evaluasi.value!!
        assertEquals(KASUS_UJI.size, h.selesai)
        assertEquals(10, h.cocokKategori)
        assertEquals(100, h.persen(h.cocokUrgensi))
        assertEquals(emptyList(), h.salah)
    }

    @Test
    fun evaluasiMencatatKasusYangSalah() = runTest {
        // AsistenKunci(benar = false) selalu menjawab Air / Tidak disebut / urgensi yang salah.
        val vm = AsistenViewModel(AsistenKunci(benar = false))
        vm.jalankanEvaluasi()
        advanceUntilIdle()
        val h = vm.evaluasi.value!!
        assertEquals(10, h.selesai)
        assertEquals(1, h.cocokKategori)   // hanya kasus 7 (keran bocor) yang memang Air
        assertEquals(3, h.cocokGedung)     // kasus 4, 7, 10 memang "Tidak disebut"
        assertEquals(0, h.cocokUrgensi)
        assertTrue(h.salah.isNotEmpty())
    }
}
