package com.akhdan.laporkampus.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private data class TabLatihan(val route: String, val label: String)

private val tabs = listOf(
    TabLatihan("home", "Home"),
    TabLatihan("search", "Search"),
    TabLatihan("profil", "Profil"),
)

// Hands-on 3: bug back stack sudah diperbaiki (popUpTo + launchSingleTop + restoreState).
@Composable
fun Handson3Screen(keluar: () -> Unit) {
    val nav = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val entry by nav.currentBackStackEntryAsState()
                val current = entry?.destination?.route
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = {
                            nav.navigate(tab.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { Column(Modifier.padding(16.dp)) { Text("Halaman Home"); Button(onClick = keluar) { Text("Keluar latihan") } } }
            composable("search") { Text("Halaman Search", Modifier.padding(16.dp)) }
            composable("profil") { Text("Halaman Profil", Modifier.padding(16.dp)) }
        }
    }
}
