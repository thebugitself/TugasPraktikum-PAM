package com.akhdan.laporkampus

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.akhdan.laporkampus.ai.AsistenGemini
import com.akhdan.laporkampus.ai.AsistenLaporan
import com.akhdan.laporkampus.ai.GEMINI_MODEL
import com.akhdan.laporkampus.ai.judulDariDeskripsi
import com.akhdan.laporkampus.di.KunciGemini
import com.akhdan.laporkampus.di.dataModule
import com.akhdan.laporkampus.di.uiModule
import com.akhdan.laporkampus.latihan.Handson1Screen
import com.akhdan.laporkampus.latihan.Handson2Screen
import com.akhdan.laporkampus.latihan.Handson3Screen
import com.akhdan.laporkampus.nav.RuteAsisten
import com.akhdan.laporkampus.nav.RuteBeranda
import com.akhdan.laporkampus.nav.RuteDetail
import com.akhdan.laporkampus.nav.RuteForm
import com.akhdan.laporkampus.nav.RuteLatihan
import com.akhdan.laporkampus.nav.RuteProfil
import com.akhdan.laporkampus.nav.TAB
import com.akhdan.laporkampus.nav.pindahTab
import com.akhdan.laporkampus.platform.Pemberitahu
import com.akhdan.laporkampus.platform.rememberIzinNotifikasi
import com.akhdan.laporkampus.ui.DaftarScreen
import com.akhdan.laporkampus.ui.DaftarViewModel
import com.akhdan.laporkampus.ui.DetailViewModel
import com.akhdan.laporkampus.ui.FormLaporanScreen
import com.akhdan.laporkampus.ui.FormLaporanViewModel
import com.akhdan.laporkampus.ui.IsianAwal
import com.akhdan.laporkampus.ui.AsistenViewModel
import com.akhdan.laporkampus.ui.LayarAsisten
import com.akhdan.laporkampus.ui.LayarDetail
import com.akhdan.laporkampus.ui.LayarProfil
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

/**
 * Titik masuk tiap platform memberi modulPlatform: Pemberitahu dan KunciGemini
 * (yang sifatnya khusus platform). Selebihnya dirakit Koin dari dataModule dan uiModule.
 */
@Composable
fun App(modulPlatform: Module = modulPlatformKosong) {
    KoinApplication(application = { modules(dataModule, uiModule, modulPlatform) }) {
        MaterialTheme { LaporKampusApp() }
    }
}

/** Dipakai pratinjau dan tes: tanpa notifikasi nyata dan tanpa kunci (jadi AsistenPalsu). */
val modulPlatformKosong = module {
    single<Pemberitahu> { com.akhdan.laporkampus.platform.PemberitahuPalsu() }
    single { KunciGemini("") }
}

@Preview
@Composable
private fun AppPreview() = App()

@Composable
fun LaporKampusApp() {
    val nav = rememberNavController()
    val pemberitahu = koinInject<Pemberitahu>()
    val asisten = koinInject<AsistenLaporan>()
    val sumberAi = if (asisten is AsistenGemini) "Gemini ($GEMINI_MODEL)" else "demo (AsistenPalsu, bukan Gemini)"
    var isianAwal by remember { mutableStateOf<IsianAwal?>(null) }
    var formKe by remember { mutableIntStateOf(0) }

    // Izin notifikasi diminta setelah laporan pertama terkirim, dari App (hidup lebih lama dari form).
    var idTerkirim by remember { mutableStateOf<Int?>(null) }
    val mintaIzinNotifikasi = rememberIzinNotifikasi { boleh ->
        val id = idTerkirim
        if (boleh && id != null) pemberitahu.tampilkan("Laporan #$id", "Laporan terkirim, menunggu ditinjau petugas.")
    }

    Scaffold(bottomBar = {
        NavigationBar {
            val entry by nav.currentBackStackEntryAsState()
            TAB.forEach { tab ->
                NavigationBarItem(
                    selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                    onClick = { pindahTab(nav, tab.rute) },
                    icon = { Icon(tab.ikon, contentDescription = null) },
                    label = { Text(tab.label) }
                )
            }
        }
    }) { padding ->
        NavHost(nav, startDestination = RuteBeranda, modifier = Modifier.padding(padding)) {
            composable<RuteBeranda> {
                val vm = koinViewModel<DaftarViewModel>()
                DaftarScreen(
                    vm,
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) },
                )
            }
            composable<RuteDetail> { entry ->
                val id = entry.toRoute<RuteDetail>().id
                val vm = koinViewModel<DetailViewModel>(key = "detail$id") { parametersOf(id) }
                val state by vm.uiState.collectAsState()
                LayarDetail(state, kembali = { nav.popBackStack() }, cobaLagi = vm::muat)
            }
            composable<RuteForm> {
                val awal = isianAwal
                LaunchedEffect(Unit) { isianAwal = null } // dipakai sekali
                val vm = koinViewModel<FormLaporanViewModel>(key = "form-$formKe") { parametersOf(awal) }
                FormLaporanScreen(
                    vm,
                    selesai = { idBaru ->
                        idTerkirim = idBaru
                        mintaIzinNotifikasi()
                        nav.navigate(RuteDetail(idBaru)) {
                            popUpTo<RuteBeranda>()
                            launchSingleTop = true
                        }
                    },
                    batal = { nav.popBackStack() },
                )
            }
            composable<RuteAsisten> {
                val vm = koinViewModel<AsistenViewModel>()
                LayarAsisten(vm, sumberAi, pakai = { saran, deskripsi ->
                    // Pakai hanya mengisi form. Laporan terkirim saat pelapor sendiri menekan Kirim.
                    isianAwal = IsianAwal(judulDariDeskripsi(deskripsi, 60), saran.kategori, saran.gedung, saran.urgensi)
                    formKe++
                    nav.navigate(RuteForm)
                })
            }
            composable<RuteProfil> {
                LayarProfil(
                    bukaDetail = { nav.navigate(RuteDetail(it)) },
                    bukaForm = { nav.navigate(RuteForm) },
                    bukaLatihan = { nav.navigate(RuteLatihan(it)) },
                )
            }
            composable<RuteLatihan> { entry ->
                val keluar = { nav.popBackStack(); Unit }
                when (entry.toRoute<RuteLatihan>().nomor) {
                    1 -> Handson1Screen(keluar)
                    2 -> Handson2Screen(keluar)
                    else -> Handson3Screen(keluar)
                }
            }
        }
    }
}
