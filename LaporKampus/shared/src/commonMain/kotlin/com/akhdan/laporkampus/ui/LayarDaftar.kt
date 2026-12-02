package com.akhdan.laporkampus.ui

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
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.PenyimpananLaporan

@Composable
fun LayarDaftar(bukaDetail: (Int) -> Unit, bukaForm: () -> Unit) {
    val daftar by PenyimpananLaporan.daftar.collectAsState()
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
                Icon(Icons.Default.Add, contentDescription = "Buat laporan")
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            DaftarLaporan(daftar, onPilih = { bukaDetail(it.id) })
        }
    }
}

@Composable
fun DaftarLaporan(daftar: List<Laporan>, onPilih: (Laporan) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("LaporKampus", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${daftar.size} laporan fasilitas", color = Color.Gray)
        }
        items(daftar, key = { it.id }) { laporan ->
            KartuLaporan(laporan, onClick = { onPilih(laporan) })
        }
    }
}

@Composable
private fun KartuLaporan(laporan: Laporan, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("#${laporan.id}  ${laporan.judul}", fontWeight = FontWeight.SemiBold)
                Text(laporan.lokasi, color = Color.Gray)
            }
            Spacer(Modifier.width(8.dp))
            LabelStatus(laporan.status)
        }
    }
}
