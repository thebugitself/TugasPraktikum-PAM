package com.akhdan.laporkampus.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.decodeToImageBitmap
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
                if (state.laporan.kategori.isNotBlank()) Text("Kategori: ${state.laporan.kategori}   Urgensi: ${state.laporan.urgensi.ifBlank { "-" }}")
                HorizontalDivider()
                Text(state.laporan.status.label())
                state.laporan.foto?.let { data ->
                    val bitmap = remember(data) { runCatching { data.decodeToImageBitmap() }.getOrNull() }
                    if (bitmap != null) {
                        Image(bitmap, contentDescription = "Foto bukti", modifier = Modifier.fillMaxWidth().height(200.dp), contentScale = ContentScale.Crop)
                    }
                }
            }
        }
    }
}
