package com.akhdan.laporkampus

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.akhdan.laporkampus.latihan.Handson1Screen
import com.akhdan.laporkampus.latihan.Handson2Screen
import com.akhdan.laporkampus.latihan.Handson2TipeScreen
import com.akhdan.laporkampus.latihan.Handson3Screen
import com.akhdan.laporkampus.nav.ModeTab
import com.akhdan.laporkampus.nav.RuteAsisten
import com.akhdan.laporkampus.nav.RuteBeranda
import com.akhdan.laporkampus.nav.RuteDetail
import com.akhdan.laporkampus.nav.RuteForm
import com.akhdan.laporkampus.nav.RuteLatihan
import com.akhdan.laporkampus.nav.RuteProfil
import com.akhdan.laporkampus.nav.TAB
import com.akhdan.laporkampus.nav.pindahTab
import com.akhdan.laporkampus.ui.DetailViewModel
import com.akhdan.laporkampus.ui.FormLaporanScreen
import com.akhdan.laporkampus.ui.LayarAsisten
import com.akhdan.laporkampus.ui.LayarDaftar
import com.akhdan.laporkampus.ui.LayarDetail
import com.akhdan.laporkampus.ui.LayarProfil
import androidx.compose.runtime.collectAsState

@Composable
@Preview
fun App() {
    MaterialTheme { LaporKampusApp() }
}

@Composable
fun LaporKampusApp() {
    val nav = rememberNavController()
    var modeTab by remember { mutableStateOf(ModeTab.PINDAH_TAB) }

    Scaffold(bottomBar = {
        NavigationBar {
            val entry by nav.currentBackStackEntryAsState()
            TAB.forEach { tab ->
                NavigationBarItem(
                    selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                    onClick = { pindahTab(nav, tab.rute, modeTab) },
                    icon = { Icon(tab.ikon, contentDescription = null) },
                    label = { Text(tab.label) }
                )
            }
        }
    }) { padding ->
        NavHost(nav, startDestination = RuteBeranda, modifier = Modifier.padding(padding)) {
            composable<RuteBeranda> {
                LayarDaftar(
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) }
                )
            }
            composable<RuteDetail> { entry ->
                val id = entry.toRoute<RuteDetail>().id
                val vm = viewModel(key = "detail$id") { DetailViewModel(id) }
                val state by vm.uiState.collectAsState()
                LayarDetail(
                    state = state,
                    kembali = { nav.popBackStack() },
                    ubah = { nav.navigate(RuteForm) },
                    ubahStatus = vm::ubahStatus,
                )
            }
            composable<RuteForm> {
                FormLaporanScreen(
                    // Setelah terkirim: buka detail laporan baru dan buang Form dari tumpukan.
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
                    modeTab = modeTab,
                    gantiMode = { modeTab = it },
                    bukaDetail = { nav.navigate(RuteDetail(it)) },
                    bukaLatihan = { nav.navigate(RuteLatihan(it)) },
                )
            }
            composable<RuteLatihan> { entry ->
                val keluar = { nav.popBackStack(); Unit }
                when (entry.toRoute<RuteLatihan>().nomor) {
                    1 -> Handson1Screen(keluar)
                    2 -> Handson2Screen(keluar)
                    22 -> Handson2TipeScreen(keluar)
                    else -> Handson3Screen(keluar)
                }
            }
        }
    }
}
