package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FormLaporanScreen(
    selesai: (idBaru: Int) -> Unit,
    batal: () -> Unit = {},
    vm: FormLaporanViewModel = viewModel { FormLaporanViewModel() }
) {
    val state by vm.uiState.collectAsState()

    // Efek samping (navigasi) tidak ditulis langsung di badan composable.
    LaunchedEffect(state.pesan) {
        val id = state.idBaru
        if (state.pesan != null && id != null) selesai(id)
    }

    Column(
        Modifier.padding(16.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = batal) { Text("< Batal") }
        Text("Buat Laporan", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(state.judul, vm::ubahJudul, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.lokasi, vm::ubahLokasi, label = { Text("Lokasi") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            state.deskripsi, vm::ubahDeskripsi, label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth(), minLines = 3
        )
        state.error?.let { Text(it, color = Color.Red) }
        Button(onClick = vm::kirim, modifier = Modifier.fillMaxWidth()) { Text("Kirim") }
    }
}
