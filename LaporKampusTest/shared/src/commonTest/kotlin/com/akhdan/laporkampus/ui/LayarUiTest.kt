package com.akhdan.laporkampus.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.akhdan.laporkampus.data.AsistenGagal
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.SumberUji
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class LayarUiTest {
    // viewModelScope butuh Main. Unconfined: coroutine langsung jalan, layar langsung ikut berubah.
    @BeforeTest fun mulai() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun selesai() = Dispatchers.resetMain()

    @Test
    fun kirimAktifSetelahFormDiisi() = runComposeUiTest {
        setContent { FormLaporanScreen(FormLaporanViewModel(SumberUji()), selesai = {}, batal = {}) }
        onNodeWithText("Kirim").assertIsNotEnabled()
        onNodeWithText("Judul").performTextInput("AC mati")
        onNodeWithText("Lokasi").performTextInput("GKU 1 R201")
        onNodeWithText("Kirim").assertIsEnabled()
    }

    @Test
    fun daftarMenampilkanLaporanDariFake() = runComposeUiTest {
        val sumber = SumberUji(listOf(Laporan(1, "AC mati", "GKU 1"), Laporan(2, "Kursi patah", "GKU 2")))
        setContent { DaftarScreen(DaftarViewModel(sumber), bukaDetail = {}, bukaForm = {}) }
        onNodeWithText("#1  AC mati").assertIsDisplayed()
        onNodeWithText("#2  Kursi patah").assertIsDisplayed()
    }

    @Test
    fun daftarGagalMenampilkanPesanDanTombolCobaLagi() = runComposeUiTest {
        val sumber = SumberUji().apply { gagal = true }
        setContent { DaftarScreen(DaftarViewModel(sumber), bukaDetail = {}, bukaForm = {}) }
        onNodeWithText("Tidak bisa terhubung. Periksa internet.").assertIsDisplayed()
        onNodeWithText("Coba lagi").assertIsDisplayed()
    }

    @Test
    fun layarAiMenampilkanPesanSaatAsistenGagal() = runComposeUiTest {
        setContent { LayarAsisten(AsistenViewModel(AsistenGagal()), sumberAi = "uji", pakai = { _, _ -> }) }
        onNodeWithText("Deskripsi kerusakan").performTextInput("AC di GKU 1 R201 netes ke meja")
        onNodeWithText("Minta saran").performClick()
        onNodeWithText("Saran AI belum bisa dibuat. Isi form secara manual.").assertIsDisplayed()
    }

    @Test
    fun detailMenampilkanLaporanDanPesanSaatGagal() = runComposeUiTest {
        setContent {
            androidx.compose.foundation.layout.Column {
                LayarDetail(DetailUiState.Ada(Laporan(7, "Stop kontak rusak", "GKU 2", "Listrik", "Tinggi")), kembali = {}, cobaLagi = {})
            }
        }
        onNodeWithText("Stop kontak rusak").assertIsDisplayed()
        onNodeWithText("Kategori: Listrik   Urgensi: Tinggi").assertIsDisplayed()
    }

    @Test
    fun detailGagalMenampilkanPesanDanCobaLagi() = runComposeUiTest {
        var dicoba = 0
        setContent { LayarDetail(DetailUiState.Gagal("Laporan tidak ditemukan."), kembali = {}, cobaLagi = { dicoba++ }) }
        onNodeWithText("Laporan tidak ditemukan.").assertIsDisplayed()
        onNodeWithText("Coba lagi").performClick()
        kotlin.test.assertEquals(1, dicoba)
    }

    @Test
    fun kartuSaranPakaiDanAbaikanMemanggilCallback() = runComposeUiTest {
        var pakai = 0; var abaikan = 0
        setContent { KartuSaran(com.akhdan.laporkampus.ai.SaranLaporan("AC", "GKU 1", "Tinggi", "licin"), { pakai++ }, { abaikan++ }) }
        onNodeWithText("Saran AI").assertIsDisplayed()
        onNodeWithText("Pakai").performClick()
        onNodeWithText("Abaikan").performClick()
        kotlin.test.assertEquals(1, pakai); kotlin.test.assertEquals(1, abaikan)
    }
}
