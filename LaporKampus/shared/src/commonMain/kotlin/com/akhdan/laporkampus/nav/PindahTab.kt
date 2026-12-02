package com.akhdan.laporkampus.nav

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/** Cara pindah tab. Bisa diganti di tab Profil untuk percobaan Bagian 2. */
enum class ModeTab(val label: String) {
    PINDAH_TAB("pindahTab (benar)"),
    NAVIGATE_POLOS("navigate polos (bug)"),
    TANPA_RESTORE("pindahTab tanpa restoreState"),
}

fun pindahTab(nav: NavController, rute: Any) {
    nav.navigate(rute) {
        popUpTo(nav.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

fun pindahTab(nav: NavController, rute: Any, mode: ModeTab) {
    when (mode) {
        ModeTab.PINDAH_TAB -> pindahTab(nav, rute)
        ModeTab.NAVIGATE_POLOS -> nav.navigate(rute)
        ModeTab.TANPA_RESTORE -> nav.navigate(rute) {
            popUpTo(nav.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            // restoreState = true  <- sengaja dihapus untuk percobaan
        }
    }
}
