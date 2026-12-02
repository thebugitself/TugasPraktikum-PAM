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
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.LaporanApi
import com.akhdan.laporkampus.data.Sumber
import com.akhdan.laporkampus.data.SumberLaporanJaringan
import com.akhdan.laporkampus.data.SumberLaporanPalsu
import com.akhdan.laporkampus.data.buatClient
import com.akhdan.laporkampus.latihan.Handson1Screen
import com.akhdan.laporkampus.latihan.Handson2Screen
import com.akhdan.laporkampus.latihan.Handson3Screen
import com.akhdan.laporkampus.nav.ModeSumber
import com.akhdan.laporkampus.nav.RuteAsisten
import com.akhdan.laporkampus.nav.RuteBeranda
import com.akhdan.laporkampus.nav.RuteDetail
import com.akhdan.laporkampus.nav.RuteForm
import com.akhdan.laporkampus.nav.RuteLatihan
import com.akhdan.laporkampus.nav.RuteProfil
import com.akhdan.laporkampus.nav.TAB
import com.akhdan.laporkampus.platform.Pemberitahu
import com.akhdan.laporkampus.platform.PemberitahuPalsu
import com.akhdan.laporkampus.platform.rememberIzinNotifikasi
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

private fun buatSumber(mode: ModeSumber): Sumber<Laporan> = when (mode) {
    ModeSumber.JARINGAN -> SumberLaporanJaringan(LaporanApi(client))
    ModeSumber.PALSU -> SumberLaporanPalsu()
    ModeSumber.SALAH_ALAMAT -> SumberLaporanJaringan(LaporanApi(client, "https://alamat-tidak-ada.invalid"))
    // "#" membuat "/todos" jatuh ke fragment, jadi server menjawab 500 untuk semua endpoint.
    ModeSumber.SERVER_500 -> SumberLaporanJaringan(LaporanApi(client, "https://httpbingo.org/status/500#"))
    // Jawaban baru datang setelah 5 detik, lalu server melempar JSON yang bukan laporan.
    ModeSumber.LAMBAT -> SumberLaporanJaringan(LaporanApi(client, "https://httpbingo.org/delay/5#"))
    ModeSumber.TIMEOUT -> SumberLaporanJaringan(LaporanApi(client, "https://httpbingo.org/delay/10#"))
}

@Composable
@Preview
fun App(pemberitahu: Pemberitahu = PemberitahuPalsu()) {
    MaterialTheme { LaporKampusApp(pemberitahu) }
}

@Composable
fun LaporKampusApp(pemberitahu: Pemberitahu) {
    val nav = rememberNavController()
    var mode by remember { mutableStateOf(ModeSumber.JARINGAN) }
    // Mengganti sumber hanya satu baris. Layar tidak tahu datanya dari mana.
    val sumber: Sumber<Laporan> = remember(mode) { buatSumber(mode) }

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
                val vm = viewModel(key = "form-$mode") { FormLaporanViewModel(sumber) }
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
            composable<RuteAsisten> { LayarAsisten() }
            composable<RuteProfil> {
                LayarProfil(
                    mode = mode,
                    gantiMode = { mode = it },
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
