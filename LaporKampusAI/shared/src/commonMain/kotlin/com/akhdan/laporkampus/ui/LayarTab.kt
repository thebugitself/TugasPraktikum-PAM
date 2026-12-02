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
import com.akhdan.laporkampus.nav.ModeAsisten
import com.akhdan.laporkampus.nav.ModeSumber
import com.akhdan.laporkampus.platform.izinKameraDiberikan
import com.akhdan.laporkampus.platform.rememberBukaPengaturan
import com.akhdan.laporkampus.platform.rememberGetar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun LayarProfil(
    mode: ModeSumber,
    gantiMode: (ModeSumber) -> Unit,
    modeAsisten: ModeAsisten,
    gantiAsisten: (ModeAsisten) -> Unit,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    bukaLatihan: (Int) -> Unit,
) {
    Column(
        Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Profil", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Akhdan Arif, Teknik Informatika ITERA", color = Color.Gray)

        HorizontalDivider()
        Text("Sumber data (uji tiga keadaan)", fontWeight = FontWeight.SemiBold)
        ModeSumber.entries.forEach { m ->
            Row(
                Modifier.fillMaxWidth().selectable(selected = m == mode, onClick = { gantiMode(m) }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = m == mode, onClick = { gantiMode(m) })
                Text(m.label)
            }
        }
        HorizontalDivider()
        Text("Asisten AI", fontWeight = FontWeight.SemiBold)
        ModeAsisten.entries.forEach { m ->
            Row(
                Modifier.fillMaxWidth().selectable(selected = m == modeAsisten, onClick = { gantiAsisten(m) }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = m == modeAsisten, onClick = { gantiAsisten(m) })
                Text(m.label)
            }
        }

        OutlinedButton(onClick = bukaForm) { Text("Buka form laporan (uji kirim gagal)") }
        OutlinedButton(onClick = { bukaDetail(99999) }) { Text("Buka detail id 99999 (404)") }

        HorizontalDivider()
        Text("Hands-on P8: fitur platform", fontWeight = FontWeight.SemiBold)
        val getar = rememberGetar()
        OutlinedButton(onClick = getar) { Text("Latihan 1: getar (vibrate)") }
        var segarkan by remember { mutableIntStateOf(0) }
        val bukaPengaturan = rememberBukaPengaturan()
        val izin = izinKameraDiberikan(segarkan)
        Text(
            if (izin) "Latihan 2: izin kamera DIBERIKAN" else "Latihan 2: izin kamera DITOLAK, foto bukti dilewati",
            color = if (izin) Color(0xFF2E7D32) else Color.Red
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { segarkan++ }) { Text("Cek ulang") }
            OutlinedButton(onClick = bukaPengaturan) { Text("Buka Pengaturan") }
        }

        HorizontalDivider()
        Text("Hands-on P6 (jsonplaceholder /users)", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { bukaLatihan(1) }) { Text("Latihan 1: Ktor client + GET") }
        OutlinedButton(onClick = { bukaLatihan(2) }) { Text("Latihan 2: repository + keadaan") }
        OutlinedButton(onClick = { bukaLatihan(3) }) { Text("Latihan 3: daftar + coba lagi") }
    }
}
