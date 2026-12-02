package com.akhdan.laporkampus

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.akhdan.laporkampus.data.BASE_URL
import com.akhdan.laporkampus.data.DriverFactory
import com.akhdan.laporkampus.data.LaporanApi
import com.akhdan.laporkampus.data.Preferensi
import com.akhdan.laporkampus.data.SumberLaporanOffline
import com.akhdan.laporkampus.db.LaporKampusDb
import com.akhdan.laporkampus.latihan.CatatanRepository
import com.akhdan.laporkampus.latihan.CatatanScreen
import com.akhdan.laporkampus.data.buatClient
import com.akhdan.laporkampus.nav.ModeSumber
import com.akhdan.laporkampus.nav.RuteAsisten
import com.akhdan.laporkampus.nav.RuteBeranda
import com.akhdan.laporkampus.nav.RuteDetail
import com.akhdan.laporkampus.nav.RuteForm
import com.akhdan.laporkampus.nav.RuteLatihan
import com.akhdan.laporkampus.nav.RuteProfil
import com.akhdan.laporkampus.nav.TAB
import com.akhdan.laporkampus.nav.pindahTab
import com.akhdan.laporkampus.ui.DaftarScreen
import com.akhdan.laporkampus.ui.DaftarViewModel
import com.akhdan.laporkampus.ui.DetailViewModel
import com.akhdan.laporkampus.ui.FormLaporanScreen
import com.akhdan.laporkampus.ui.FormLaporanViewModel
import com.akhdan.laporkampus.ui.LayarAsisten
import com.akhdan.laporkampus.ui.LayarDetail
import com.akhdan.laporkampus.ui.LayarProfil

// Satu HttpClient untuk seluruh aplikasi.
private val client = buatClient()

private fun baseUrl(mode: ModeSumber) = when (mode) {
    ModeSumber.JARINGAN -> BASE_URL
    ModeSumber.SALAH_ALAMAT -> "https://alamat-tidak-ada.invalid"
    // "#" membuat "/todos" jatuh ke fragment, jadi server menjawab 500 untuk semua endpoint.
    ModeSumber.SERVER_500 -> "https://httpbingo.org/status/500#"
}

@Composable
@Preview
fun App(driverFactory: DriverFactory) {
    MaterialTheme { LaporKampusApp(driverFactory) }
}

@Composable
fun LaporKampusApp(driverFactory: DriverFactory) {
    val nav = rememberNavController()
    // Database dibuat sekali di tingkat aplikasi, sama seperti HttpClient.
    val db = remember { LaporKampusDb(driverFactory.createDriver()) }
    val preferensi = remember { Preferensi(db.preferensiQueries) }
    val jumlahDibuka = remember { preferensi.hitungBuka() }
    var mode by remember {
        mutableStateOf(ModeSumber.entries.firstOrNull { it.name == preferensi.ambil("mode_jaringan") } ?: ModeSumber.JARINGAN)
    }
    // Database sama di semua mode: hanya jaringan yang berganti.
    val sumber = remember(mode) { SumberLaporanOffline(db, LaporanApi(client, baseUrl(mode))) }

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
                val vm = viewModel(key = "daftar-$mode") { DaftarViewModel(sumber) }
                DaftarScreen(
                    vm,
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) },
                )
            }
            composable<RuteDetail> { entry ->
                val id = entry.toRoute<RuteDetail>().id
                val vm = viewModel(key = "detail$id-$mode") { DetailViewModel(id, sumber) }
                val state by vm.uiState.collectAsState()
                LayarDetail(state, kembali = { nav.popBackStack() }, cobaLagi = vm::muat)
            }
            composable<RuteForm> {
                val vm = viewModel(key = "form-$mode") { FormLaporanViewModel(sumber, db.drafQueries) }
                FormLaporanScreen(
                    vm,
                    selesai = { idBaru ->
                        nav.navigate(RuteDetail(idBaru)) {
                            popUpTo<RuteBeranda>()
                            launchSingleTop = true
                        }
                    },
                    batal = { nav.popBackStack() },
                )
            }
            composable<RuteAsisten> { LayarAsisten() }
            composable<RuteProfil> {
                LayarProfil(
                    mode = mode,
                    gantiMode = { mode = it; preferensi.simpan("mode_jaringan", it.name) },
                    jumlahDibuka = jumlahDibuka,
                    bukaDetail = { nav.navigate(RuteDetail(it)) },
                    bukaForm = { nav.navigate(RuteForm) },
                    bukaCatatan = { nav.navigate(RuteLatihan(4)) },
                )
            }
            composable<RuteLatihan> { entry ->
                val repo = remember { CatatanRepository(db.catatanQueries) }
                CatatanScreen(repo, keluar = { nav.popBackStack() })
            }
        }
    }
}
