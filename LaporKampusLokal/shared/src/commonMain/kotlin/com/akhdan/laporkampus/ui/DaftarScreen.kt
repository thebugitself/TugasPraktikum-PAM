package com.akhdan.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.akhdan.laporkampus.data.Laporan

@Composable
fun DaftarScreen(vm: DaftarViewModel, bukaDetail: (Int) -> Unit, bukaForm: () -> Unit) {
    val laporan by vm.laporan.collectAsState()
    val pesan by vm.pesan.collectAsState()
    val menyegarkan by vm.menyegarkan.collectAsState()
    Column(Modifier.fillMaxSize()) {
        pesan?.let { teks ->
            Row(
                Modifier.fillMaxWidth().background(Color(0xFFF6EDCF)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(teks, Modifier.weight(1f))
                TextButton(onClick = vm::segarkan) { Text("Coba lagi") }
            }
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                // Memuat hanya perlu saat database masih kosong (pemakaian pertama).
                laporan.isEmpty() && menyegarkan -> CircularProgressIndicator()
                laporan.isEmpty() -> PesanKosong(vm::segarkan)
                else -> LayarDaftar(laporan, bukaDetail, bukaForm)
            }
        }
    }
}

@Composable
fun PesanGagal(pesan: String, onCobaLagi: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(24.dp)
    ) {
        Text(pesan, color = Color.Red, fontWeight = FontWeight.SemiBold)
        Button(onClick = onCobaLagi) { Text("Coba lagi") }
    }
}

@Composable
fun PesanKosong(onCobaLagi: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(24.dp)
    ) {
        Text("Belum ada data tersimpan.", fontWeight = FontWeight.SemiBold)
        Button(onClick = onCobaLagi) { Text("Coba lagi") }
    }
}

@Composable
fun LayarDaftar(daftar: List<Laporan>, bukaDetail: (Int) -> Unit, bukaForm: () -> Unit) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
                Icon(Icons.Default.Add, contentDescription = "Buat laporan")
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("LaporKampus", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${daftar.size} laporan tersimpan di perangkat", color = Color.Gray)
                }
                items(daftar, key = { it.id }) { laporan ->
                    Card(Modifier.fillMaxWidth().clickable { bukaDetail(laporan.id) }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("#${laporan.id}  ${laporan.judul}", fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Text(laporan.lokasi, color = Color.Gray)
                            }
                            Spacer(Modifier.width(8.dp))
                            LabelStatus(laporan.status)
                        }
                    }
                }
            }
        }
    }
}
