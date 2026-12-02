package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.ai.SaranLaporan

@Composable
fun LayarAsisten(vm: AsistenViewModel, sumberAi: String, pakai: (SaranLaporan, String) -> Unit) {
    val ui by vm.ui.collectAsState()
    val evaluasi by vm.evaluasi.collectAsState()
    var deskripsi by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Asisten AI", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Sumber: $sumberAi", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(
            deskripsi, { deskripsi = it },
            label = { Text("Deskripsi kerusakan") },
            minLines = 3, modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Teks ini diproses layanan AI. Jangan tulis NIM, nomor HP, atau nama orang.",
            color = Color.Gray, fontSize = 12.sp
        )
        Button(
            onClick = { vm.minta(deskripsi) },
            enabled = ui != AsistenUiState.Memuat && deskripsi.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Minta saran") }

        when (val s = ui) {
            AsistenUiState.Kosong -> {}
            AsistenUiState.Memuat -> CircularProgressIndicator()
            is AsistenUiState.Saran -> KartuSaran(s.isi, onPakai = { pakai(s.isi, deskripsi) }, onAbaikan = vm::abaikan)
            is AsistenUiState.Gagal -> Text(s.pesan, color = Color.Red)
        }

        HorizontalDivider()
        Text("Uji 10 kasus", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = vm::jalankanEvaluasi) { Text("Jalankan 10 kasus uji") }
        evaluasi?.let { h ->
            Text("Selesai ${h.selesai} dari ${h.total}" + if (h.gagal > 0) ", gagal ${h.gagal}" else "")
            if (h.selesai > 0) {
                Text("Kategori: ${h.cocokKategori}/${h.selesai} = ${h.persen(h.cocokKategori)}%")
                Text("Gedung: ${h.cocokGedung}/${h.selesai} = ${h.persen(h.cocokGedung)}%")
                Text("Urgensi: ${h.cocokUrgensi}/${h.selesai} = ${h.persen(h.cocokUrgensi)}%")
            }
            h.salah.forEach { Text(it, fontSize = 12.sp, color = Color.Gray) }
        }
    }
}
