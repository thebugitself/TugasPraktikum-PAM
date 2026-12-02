package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FormLaporanScreen(vm: FormLaporanViewModel, selesai: (idBaru: Int) -> Unit, batal: () -> Unit) {
    val state by vm.uiState.collectAsState()

    // Pesan gagal TIDAK boleh memicu kembali ke daftar: pakai terkirim, bukan pesan != null.
    LaunchedEffect(state.idBaru) {
        state.idBaru?.let(selesai)
    }

    Column(Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = batal) { Text("< Batal") }
        Text("Buat Laporan", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(state.judul, vm::ubahJudul, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.lokasi, vm::ubahLokasi, label = { Text("Lokasi") }, modifier = Modifier.fillMaxWidth())
        state.pesan?.let { Text(it, color = if (state.terkirim) Color(0xFF2E7D32) else Color.Red) }
        Button(onClick = vm::kirim, enabled = state.bisaKirim, modifier = Modifier.fillMaxWidth()) {
            if (state.sedangMengirim) CircularProgressIndicator(Modifier.padding(2.dp), strokeWidth = 2.dp)
            else Text("Kirim")
        }
    }
}
