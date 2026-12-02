package com.akhdan.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akhdan.laporkampus.nav.ModeSumber

@Composable
fun LayarAsisten() {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Asisten AI", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Diisi di Modul 9.", color = Color.Gray)
    }
}

@Composable
fun LayarProfil(
    mode: ModeSumber,
    gantiMode: (ModeSumber) -> Unit,
    jumlahDibuka: Int,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    bukaCatatan: () -> Unit,
) {
    Column(
        Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Profil", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Akhdan Arif, Teknik Informatika ITERA", color = Color.Gray)
        Text("Aplikasi dibuka $jumlahDibuka kali (tersimpan di database)", color = Color.Gray)

        HorizontalDivider()
        Text("Jaringan (uji offline-first)", fontWeight = FontWeight.SemiBold)
        ModeSumber.entries.forEach { m ->
            Row(
                Modifier.fillMaxWidth().selectable(selected = m == mode, onClick = { gantiMode(m) }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = m == mode, onClick = { gantiMode(m) })
                Text(m.label)
            }
        }
        OutlinedButton(onClick = bukaForm) { Text("Buka form laporan (uji draf)") }
        OutlinedButton(onClick = { bukaDetail(99999) }) { Text("Buka detail id 99999 (tidak ada)") }

        HorizontalDivider()
        Text("Hands-on P7", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = bukaCatatan) { Text("Latihan 2 dan 3: catatan offline") }
    }
}
