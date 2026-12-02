package com.akhdan.laporkampus.ui

import com.akhdan.laporkampus.data.Laporan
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
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarDetailViewModelTest {
    private val contoh = listOf(Laporan(1, "AC mati", "GKU 1"), Laporan(2, "Kursi patah", "GKU 2"))

    @BeforeTest fun mulai() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun selesai() = Dispatchers.resetMain()

    @Test
    fun daftarAwalnyaMemuatLaluBerhasil() = runTest {
        val vm = DaftarViewModel(SumberUji(contoh))
        assertEquals(DaftarUiState.Memuat, vm.uiState.value)
        advanceUntilIdle()
        assertEquals(DaftarUiState.Berhasil(contoh), vm.uiState.value)
    }

    @Test
    fun daftarGagalLaluCobaLagiBerhasil() = runTest {
        val sumber = SumberUji(contoh).apply { gagal = true }
        val vm = DaftarViewModel(sumber)
        advanceUntilIdle()
        assertIs<DaftarUiState.Gagal>(vm.uiState.value)
        sumber.gagal = false          // internet kembali, pengguna menekan Coba lagi
        vm.muat()
        advanceUntilIdle()
        assertIs<DaftarUiState.Berhasil>(vm.uiState.value)
    }

    @Test
    fun segarkanGagalMembiarkanDaftarLama() = runTest {
        val sumber = SumberUji(contoh)
        val vm = DaftarViewModel(sumber)
        advanceUntilIdle()
        sumber.gagal = true
        vm.segarkan()
        advanceUntilIdle()
        assertEquals(DaftarUiState.Berhasil(contoh), vm.uiState.value)
    }

    @Test
    fun detailMenemukanLaporanDariId() = runTest {
        val vm = DetailViewModel(2, SumberUji(contoh))
        advanceUntilIdle()
        val state = assertIs<DetailUiState.Ada>(vm.uiState.value)
        assertEquals("Kursi patah", state.laporan.judul)
    }

    @Test
    fun detailIdTidakAdaMenjadiGagalBukanCrash() = runTest {
        val vm = DetailViewModel(99, SumberUji(contoh))
        advanceUntilIdle()
        val state = assertIs<DetailUiState.Gagal>(vm.uiState.value)
        assertEquals("Laporan tidak ditemukan.", state.pesan)   // NoSuchElementException diterjemahkan
    }
}
