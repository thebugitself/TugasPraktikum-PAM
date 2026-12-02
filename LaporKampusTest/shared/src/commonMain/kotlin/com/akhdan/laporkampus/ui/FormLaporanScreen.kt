package com.akhdan.laporkampus.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.ai.KATEGORI
import com.akhdan.laporkampus.ai.URGENSI
import com.akhdan.laporkampus.domain.GEDUNG_KAMPUS
import com.akhdan.laporkampus.platform.rememberAmbilFoto
import com.akhdan.laporkampus.platform.rememberAmbilLokasi
import com.akhdan.laporkampus.platform.rememberBukaPengaturan
import org.jetbrains.compose.resources.decodeToImageBitmap

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormLaporanScreen(vm: FormLaporanViewModel, selesai: (idBaru: Int) -> Unit, batal: () -> Unit) {
    val state by vm.uiState.collectAsState()
    val ambilFoto = rememberAmbilFoto(vm::lampirkanFoto)
    val ambilLokasi = rememberAmbilLokasi(vm::terapkanLokasi)
    val bukaPengaturan = rememberBukaPengaturan()

    // Pesan gagal TIDAK boleh memicu kembali ke daftar: pakai terkirim, bukan pesan != null.
    LaunchedEffect(state.idBaru) {
        state.idBaru?.let(selesai)
    }

    Column(
        Modifier.padding(16.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = batal) { Text("< Batal") }
        Text("Buat Laporan", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(state.judul, vm::ubahJudul, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(state.lokasi, vm::ubahLokasi, label = { Text("Lokasi") }, modifier = Modifier.fillMaxWidth())

        if (state.dariAi) Text("Diisi dari saran AI. Periksa dan ubah bila perlu.", color = Color.Gray)
        Text("Kategori", fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            KATEGORI.forEach { k -> FilterChip(selected = state.kategori == k, onClick = { vm.ubahKategori(k) }, label = { Text(k) }) }
        }
        Text("Urgensi", fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            URGENSI.forEach { u -> FilterChip(selected = state.urgensi == u, onClick = { vm.ubahUrgensi(u) }, label = { Text(u) }) }
        }

        // Lokasi: tombol otomatis, atau pilih gedung dari daftar (jalur saat izin ditolak).
        OutlinedButton(onClick = ambilLokasi) { Text("Gedung terdekat") }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            GEDUNG_KAMPUS.keys.forEach { nama ->
                AssistChip(onClick = { vm.pilihGedung(nama) }, label = { Text(nama) })
            }
        }
        state.infoLokasi?.let { Text(it, color = Color.Gray) }
        if (state.izinLokasiDitolak) TextButton(onClick = bukaPengaturan) { Text("Buka Pengaturan") }

        // Kamera: foto bukti, boleh dilewati.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = ambilFoto) { Text("Ambil foto bukti") }
            if (state.foto != null) TextButton(onClick = vm::hapusFoto) { Text("Hapus foto") }
        }
        state.foto?.let { data ->
            val bitmap = remember(data) { runCatching { data.decodeToImageBitmap() }.getOrNull() }
            if (bitmap != null) {
                Image(bitmap, contentDescription = "Foto bukti", modifier = Modifier.fillMaxWidth().height(160.dp), contentScale = ContentScale.Crop)
            }
            Text("Foto terlampir, ${data.size / 1024} KB", color = Color.Gray)
        }
        state.infoFoto?.let { Text(it, color = Color.Gray) }
        if (state.izinKameraDitolak) TextButton(onClick = bukaPengaturan) { Text("Buka Pengaturan") }

        state.pesan?.let { Text(it, color = if (state.terkirim) Color(0xFF2E7D32) else Color.Red) }
        Button(onClick = vm::kirim, enabled = state.bisaKirim, modifier = Modifier.fillMaxWidth()) {
            if (state.sedangMengirim) CircularProgressIndicator(Modifier.padding(2.dp), strokeWidth = 2.dp)
            else Text("Kirim")
        }
    }
}
