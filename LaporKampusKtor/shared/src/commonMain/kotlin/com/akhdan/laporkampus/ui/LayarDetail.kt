package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.data.label

@Composable
fun LayarDetail(state: DetailUiState, kembali: () -> Unit, cobaLagi: () -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = kembali) { Text("< Kembali") }
        when (state) {
            DetailUiState.Memuat -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            is DetailUiState.Gagal -> PesanGagal(state.pesan, cobaLagi)
            is DetailUiState.Ada -> {
                Text("Laporan #${state.laporan.id}", color = Color.Gray)
                Text(state.laporan.judul, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(state.laporan.lokasi, color = Color.Gray)
                LabelStatus(state.laporan.status)
                HorizontalDivider()
                Text(state.laporan.status.label())
            }
        }
    }
}
