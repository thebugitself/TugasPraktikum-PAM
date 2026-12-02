package com.akhdan.laporkampus.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// Hands-on 1: NavHost dasar. Layar menerima lambda, bukan NavController.
@Composable
fun Handson1Screen(keluar: () -> Unit) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            Column(Modifier.padding(16.dp)) {
                Text("Home Screen")
                Button(onClick = { nav.navigate("detail") }) { Text("Buka Detail") }
                Button(onClick = keluar) { Text("Keluar latihan") }
            }
        }
        composable("detail") {
            Column(Modifier.padding(16.dp)) {
                Text("Detail Screen")
                Button(onClick = { nav.popBackStack() }) { Text("< Kembali") }
            }
        }
    }
}
