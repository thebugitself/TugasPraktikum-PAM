package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.ai.SaranLaporan

/** AI menyarankan, pelapor memutuskan: diberi label, bisa diabaikan, tidak tersimpan otomatis. */
@Composable
fun KartuSaran(saran: SaranLaporan, onPakai: () -> Unit, onAbaikan: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Saran AI", fontWeight = FontWeight.Bold)
            Text("Kategori: ${saran.kategori}")
            Text("Gedung: ${saran.gedung}")
            Text("Urgensi: ${saran.urgensi}")
            if (saran.alasan.isNotBlank()) Text(saran.alasan, fontSize = 12.sp, color = Color.Gray)
            Text("Ini hanya saran. Periksa dan ubah di form sebelum mengirim.", fontSize = 12.sp, color = Color.Gray)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onAbaikan) { Text("Abaikan") }
                Button(onClick = onPakai) { Text("Pakai") }
            }
        }
    }
}
