package com.akhdan.laporkampus.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

private data class Item(val id: Int, val nama: String)

private val daftarItem = listOf(
    Item(1, "Buku Kotlin"),
    Item(2, "Laptop"),
    Item(3, "Headphone"),
)

// ---- Versi rute string (soal hands-on) ----
@Composable
fun Handson2Screen(keluar: () -> Unit) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            DaftarItem(onPilih = { nav.navigate("detail/$it") }, keluar = keluar)
        }
        composable(
            route = "detail/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { entry ->
            val itemId = entry.arguments?.getInt("itemId") ?: -1
            DetailItem(itemId, kembali = { nav.popBackStack() })
        }
    }
}

// ---- Tantangan: rute bertipe + toRoute ----
@Serializable private object RuteHome
@Serializable private data class RuteItem(val itemId: Int)

@Composable
fun Handson2TipeScreen(keluar: () -> Unit) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = RuteHome) {
        composable<RuteHome> {
            DaftarItem(onPilih = { nav.navigate(RuteItem(it)) }, keluar = keluar)
        }
        composable<RuteItem> { entry ->
            val rute: RuteItem = entry.toRoute()
            DetailItem(rute.itemId, kembali = { nav.popBackStack() })
        }
    }
}

@Composable
private fun DaftarItem(onPilih: (Int) -> Unit, keluar: () -> Unit) {
    Column(Modifier.padding(16.dp)) {
        Text("Daftar Item")
        daftarItem.forEach { item ->
            Button(onClick = { onPilih(item.id) }) { Text(item.nama) }
        }
        Button(onClick = keluar) { Text("Keluar latihan") }
    }
}

@Composable
private fun DetailItem(itemId: Int, kembali: () -> Unit) {
    val item = daftarItem.find { it.id == itemId }
    Column(Modifier.padding(16.dp)) {
        Text("Detail Item")
        Text("ID: $itemId")
        Text("Nama: ${item?.nama ?: "(tidak ditemukan)"}")
        Button(onClick = kembali) { Text("< Kembali") }
    }
}
