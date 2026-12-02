package com.akhdan.laporkampus.di

import com.akhdan.laporkampus.ai.AsistenGemini
import com.akhdan.laporkampus.ai.AsistenLaporan
import com.akhdan.laporkampus.ai.AsistenPalsu
import com.akhdan.laporkampus.data.AsistenGagal
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.Sumber
import com.akhdan.laporkampus.data.SumberLaporanJaringan
import com.akhdan.laporkampus.data.SumberUji
import com.akhdan.laporkampus.platform.Pemberitahu
import com.akhdan.laporkampus.platform.PemberitahuPalsu
import com.akhdan.laporkampus.ui.AsistenViewModel
import com.akhdan.laporkampus.ui.DaftarViewModel
import com.akhdan.laporkampus.ui.DetailViewModel
import com.akhdan.laporkampus.ui.FormLaporanViewModel
import com.akhdan.laporkampus.ui.IsianAwal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class ModulAplikasiTest : KoinTest {
    // uiModule SAMA PERSIS dengan yang dipakai aplikasi. Hanya modul data yang diganti.
    private val modulUji = module {
        single<Sumber<Laporan>> { SumberUji() }
        single<AsistenLaporan> { AsistenGagal() }
    }

    @BeforeTest fun mulai() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun selesai() { stopKoin(); Dispatchers.resetMain() }

    @Test
    fun semuaViewModelDirakitKoinDenganModulUji() {
        startKoin { modules(uiModule, modulUji) }
        assertFalse(get<FormLaporanViewModel> { parametersOf(null) }.uiState.value.bisaKirim)
        get<DaftarViewModel>()
        get<AsistenViewModel>()
        get<DetailViewModel> { parametersOf(1) }
        get<FormLaporanViewModel> { parametersOf(IsianAwal("j", "AC", "GKU 1", "Rendah")) }
    }

    @Test
    fun sumberDibagiSatuUntukSemuaLayar() {
        startKoin { modules(uiModule, modulUji) }
        // single, bukan factory: form dan detail melihat sumber yang sama.
        assertSame(get<Sumber<Laporan>>(), get<Sumber<Laporan>>())
    }

    @Test
    fun modulDataAsliLengkapDanMemilihAsistenPalsuTanpaKunci() {
        startKoin { modules(dataModule, uiModule, platformUji(kunci = "")) }
        assertIs<SumberLaporanJaringan>(get<Sumber<Laporan>>())
        assertIs<AsistenPalsu>(get<AsistenLaporan>())
        get<DaftarViewModel>()   // seluruh rantai: HttpClient -> LaporanApi -> Sumber -> ViewModel
    }

    @Test
    fun modulDataMemilihGeminiBilaKunciAda() {
        startKoin { modules(dataModule, uiModule, platformUji(kunci = "kunci-uji")) }
        assertIs<AsistenGemini>(get<AsistenLaporan>())
    }

    private fun platformUji(kunci: String) = module {
        single<Pemberitahu> { PemberitahuPalsu() }
        single { KunciGemini(kunci) }
    }
}
