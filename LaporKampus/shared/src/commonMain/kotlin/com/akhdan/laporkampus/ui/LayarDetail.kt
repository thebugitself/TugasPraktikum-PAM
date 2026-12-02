package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.data.StatusLaporan
import com.akhdan.laporkampus.data.label

@Composable
fun LayarDetail(
    state: DetailUiState,
    kembali: () -> Unit,
    ubah: () -> Unit = {},
    ubahStatus: (StatusLaporan) -> Unit = {},
) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = kembali) { Text("< Kembali") }
        when (state) {
            DetailUiState.Memuat -> CircularProgressIndicator()
            DetailUiState.TidakDitemukan -> Text("Laporan tidak ditemukan", fontSize = 20.sp, color = Color.Red)
            is DetailUiState.Ada -> {
                Text("Laporan #${state.laporan.id}", color = Color.Gray)
                Text(state.laporan.judul, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(state.laporan.lokasi, color = Color.Gray)
                LabelStatus(state.laporan.status)
                Text(state.laporan.status.label())
                HorizontalDivider()
                Text(state.laporan.deskripsi)
                HorizontalDivider()
                Text("Ubah status (uji layar ikut berubah):", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusLaporan.entries.forEach { s ->
                        if (s == state.laporan.status) Button(onClick = { ubahStatus(s) }) { Text(s.name) }
                        else OutlinedButton(onClick = { ubahStatus(s) }) { Text(s.name) }
                    }
                }
                OutlinedButton(onClick = ubah) { Text("Ubah laporan") }
            }
        }
    }
}
